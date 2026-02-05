package com.example.service.service;

import com.example.service.entity.BookFile;
import com.example.service.repository.BookFileRepository;
import org.apache.commons.lang3.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

@Service
public class BookConversionService {
    private static final int MAX_FILE_SIZE = 50 * 1024 * 1024; // 50MB лимит
    private static final Logger logger = LoggerFactory.getLogger(BookConversionService.class);

    @Autowired
    private BookFileStorageService storageService;

    @Autowired
    private BookFileRepository bookFileRepository;

    @Async("bookConversionExecutor")
    public void convertBookToHtmlAsync(Long bookFileId) {
        BookFile bookFile = null;
        try {
            Optional<BookFile> optionalBookFile = bookFileRepository.findById(bookFileId);
            if (!optionalBookFile.isPresent()) {
                logger.error("BookFile not found with ID: {}", bookFileId);
                return;
            }
            bookFile = optionalBookFile.get();
            updateProgress(bookFile, 10, BookFile.ConversionStatus.PROCESSING);

            logger.info("Начата конвертация книги: {}", bookFile.getOriginalFileName());

            Path bookPath = storageService.getBookFilePath(bookFile);

            // Проверяем размер файла
            long fileSize = Files.size(bookPath);
            if (fileSize > MAX_FILE_SIZE) {
                throw new IOException("Файл слишком большой: " + (fileSize / 1024 / 1024) + "MB. Максимум: " + (MAX_FILE_SIZE / 1024 / 1024) + "MB");
            }

            updateProgress(bookFile, 20, BookFile.ConversionStatus.PROCESSING);

            // Определяем формат и конвертируем
            String htmlContent = convertBasedOnFormat(bookPath, bookFile);

            updateProgress(bookFile, 70, BookFile.ConversionStatus.PROCESSING);

            storageService.saveHtmlContent(bookFile, htmlContent);

            bookFile.setConversionStatus(BookFile.ConversionStatus.COMPLETED);
            bookFile.setConversionProgress(100);
            bookFile.setTotalPages(calculateTotalPages(htmlContent));
            bookFile.setFileSize(fileSize);
            bookFileRepository.save(bookFile);

            logger.info("Конвертация завершена: {}", bookFile.getOriginalFileName());

        } catch (Exception e) {
            logger.error("Ошибка при конвертации книги ID: {}", bookFileId, e);
            if (bookFile != null) {
                bookFile.setConversionStatus(BookFile.ConversionStatus.FAILED);
                bookFileRepository.save(bookFile);
            }
        }
    }

    private String convertBasedOnFormat(Path filePath, BookFile bookFile) throws Exception {
        String fileName = filePath.getFileName().toString().toLowerCase();

        if (fileName.endsWith(".txt")) {
            return convertTxtFile(filePath);
        } else if (fileName.endsWith(".pdf")) {
            return convertPdfFile(filePath, bookFile);
        } else if (fileName.endsWith(".epub")) {
            return convertEpubFile(filePath, bookFile);
        } else if (fileName.endsWith(".fb2") || fileName.endsWith(".fb2.zip")) {
            return convertFb2File(filePath);
        } else if (fileName.endsWith(".html") || fileName.endsWith(".htm")) {
            return convertHtmlFile(filePath);
        } else {
            // Пытаемся как текстовый файл
            return convertAsText(filePath);
        }
    }

    private String convertTxtFile(Path filePath) throws Exception {
        // Читаем файл построчно с определением кодировки
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            boolean firstParagraph = true;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    // Пустая строка - новый параграф
                    content.append("</p><p>");
                    firstParagraph = false;
                } else {
                    if (firstParagraph) {
                        content.append("<p>");
                        firstParagraph = false;
                    }
                    content.append(StringEscapeUtils.escapeHtml4(line)).append("<br>");
                }
            }

            if (content.length() == 0) {
                content.append("<p>");
            }
            content.append("</p>");
        }

        return wrapInHtmlTemplate(content.toString(), "Текстовая книга");
    }

    private String convertPdfFile(Path filePath, BookFile bookFile) throws Exception {
        // Если нет PDF библиотеки, используем fallback
        updateProgress(bookFile, 30, BookFile.ConversionStatus.PROCESSING);

        // Fallback: пробуем извлечь текст через команду (если на сервере есть pdftotext)
        try {
            ProcessBuilder pb = new ProcessBuilder("pdftotext", filePath.toString(), "-");
            Process process = pb.start();

            StringBuilder text = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    text.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();
            if (exitCode == 0 && text.length() > 0) {
                updateProgress(bookFile, 50, BookFile.ConversionStatus.PROCESSING);
                return wrapInHtmlTemplate(
                        StringEscapeUtils.escapeHtml4(text.toString()).replace("\n", "<br>"),
                        bookFile.getOriginalFileName()
                );
            }
        } catch (Exception e) {
            logger.warn("pdftotext не доступен: {}", e.getMessage());
        }

        // Ultimate fallback: читаем как бинарный и показываем сообщение
        updateProgress(bookFile, 60, BookFile.ConversionStatus.PROCESSING);
        return wrapInHtmlTemplate(
                "<div style='text-align: center; padding: 50px;'>" +
                        "<h3>PDF файл: " + StringEscapeUtils.escapeHtml4(bookFile.getOriginalFileName()) + "</h3>" +
                        "<p>Для просмотра PDF файлов установите PDF библиотеку в проект:</p>" +
                        "<pre>implementation 'org.apache.pdfbox:pdfbox:2.0.27'</pre>" +
                        "</div>",
                "PDF книга"
        );
    }

    private String convertEpubFile(Path filePath, BookFile bookFile) throws Exception {
        // EPUB это ZIP архив с XHTML файлами
        try (ZipFile zipFile = new ZipFile(filePath.toFile())) {
            StringBuilder htmlContent = new StringBuilder();

            // Ищем файлы с содержанием
            zipFile.stream()
                    .filter(entry -> !entry.isDirectory())
                    .filter(entry -> entry.getName().toLowerCase().endsWith(".xhtml") ||
                            entry.getName().toLowerCase().endsWith(".html") ||
                            entry.getName().toLowerCase().endsWith(".htm"))
                    .forEach(entry -> {
                        try (InputStream is = zipFile.getInputStream(entry);
                             BufferedReader reader = new BufferedReader(
                                     new InputStreamReader(is, StandardCharsets.UTF_8))) {

                            String line;
                            while ((line = reader.readLine()) != null) {
                                htmlContent.append(line).append("\n");
                            }

                        } catch (Exception e) {
                            logger.warn("Ошибка чтения файла EPUB: {}", entry.getName(), e);
                        }
                    });

            if (htmlContent.length() > 0) {
                updateProgress(bookFile, 50, BookFile.ConversionStatus.PROCESSING);
                return htmlContent.toString();
            }
        }

        // Fallback: показываем информацию о файле
        return wrapInHtmlTemplate(
                "<div style='text-align: center; padding: 50px;'>" +
                        "<h3>EPUB файл: " + StringEscapeUtils.escapeHtml4(bookFile.getOriginalFileName()) + "</h3>" +
                        "<p>Для полной поддержки EPUB установите библиотеку:</p>" +
                        "<pre>implementation 'nl.siegmann.epublib:epublib-core:3.1'</pre>" +
                        "</div>",
                "EPUB книга"
        );
    }

    private String convertFb2File(Path filePath) throws Exception {
        // FB2 это XML файл
        String content = Files.readString(filePath, StandardCharsets.UTF_8);

        // Простая конвертация FB2 тегов в HTML (базовая)
        String html = content
                .replaceAll("<\\?xml[^>]*\\?>", "")
                .replaceAll("<description>.*?</description>", "")
                .replaceAll("<body>", "<div class='fb2-body'>")
                .replaceAll("</body>", "</div>")
                .replaceAll("<section>", "<div class='section'>")
                .replaceAll("</section>", "</div>")
                .replaceAll("<title>", "<h2>")
                .replaceAll("</title>", "</h2>")
                .replaceAll("<p>", "<p>")
                .replaceAll("</p>", "</p>")
                .replaceAll("<empty-line/>", "<br><br>")
                .replaceAll("<strong>", "<strong>")
                .replaceAll("</strong>", "</strong>")
                .replaceAll("<emphasis>", "<em>")
                .replaceAll("</emphasis>", "</em>");

        // Убираем лишние теги
        html = html.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();

        return wrapInHtmlTemplate(
                "<div class='fb2-book'>" + StringEscapeUtils.escapeHtml4(html) + "</div>",
                "FB2 книга"
        );
    }

    private String convertHtmlFile(Path filePath) throws Exception {
        String content = Files.readString(filePath, StandardCharsets.UTF_8);
        return wrapInHtmlTemplate(content, "HTML книга");
    }

    private String convertAsText(Path filePath) throws Exception {
        // Пытаемся определить кодировку и прочитать как текст
        try {
            String content = Files.readString(filePath, StandardCharsets.UTF_8);
            return wrapInHtmlTemplate(
                    StringEscapeUtils.escapeHtml4(content).replace("\n", "<br>"),
                    "Текст"
            );
        } catch (Exception e) {
            // Если не UTF-8, пробуем другие кодировки
            byte[] bytes = Files.readAllBytes(filePath);
            for (String encoding : new String[]{"UTF-8", "Windows-1251", "KOI8-R", "ISO-8859-1"}) {
                try {
                    String content = new String(bytes, encoding);
                    if (content.contains(" ") || content.contains("\n")) {
                        return wrapInHtmlTemplate(
                                StringEscapeUtils.escapeHtml4(content).replace("\n", "<br>"),
                                "Документ"
                        );
                    }
                } catch (Exception ignored) {}
            }

            throw new IOException("Не удалось прочитать файл как текст");
        }
    }

    private String wrapInHtmlTemplate(String content, String title) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>%s</title>
                <style>
                    body {
                        font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, sans-serif;
                        line-height: 1.6;
                        max-width: 800px;
                        margin: 0 auto;
                        padding: 20px;
                        color: #333;
                        background: #f8f9fa;
                    }
                    .content {
                        background: white;
                        padding: 30px;
                        border-radius: 10px;
                        box-shadow: 0 2px 10px rgba(0,0,0,0.1);
                    }
                    h1, h2, h3 {
                        color: #2c3e50;
                        margin-top: 1.5em;
                    }
                    p {
                        margin: 1em 0;
                        text-align: justify;
                    }
                    .page-break {
                        page-break-after: always;
                    }
                    @media (max-width: 600px) {
                        body {
                            padding: 10px;
                        }
                        .content {
                            padding: 15px;
                        }
                    }
                </style>
            </head>
            <body>
                <div class="content">
                    %s
                </div>
            </body>
            </html>
            """.formatted(StringEscapeUtils.escapeHtml4(title), content);
    }

    private void updateProgress(BookFile bookFile, int progress, BookFile.ConversionStatus status) {
        bookFile.setConversionProgress(progress);
        bookFile.setConversionStatus(status);
        // Сохраняем не каждый раз, а только при значительных изменениях
        if (progress % 20 == 0 || progress == 100) {
            bookFileRepository.save(bookFile);
        }
    }

    private Integer calculateTotalPages(String htmlContent) {
        // Более точный расчет - считаем только текст без тегов
        String textOnly = htmlContent
                .replaceAll("<[^>]+>", " ")
                .replaceAll("\\s+", " ")
                .trim();

        int charsPerPage = 2500; // Средняя страница
        return Math.max(1, textOnly.length() / charsPerPage);
    }
}