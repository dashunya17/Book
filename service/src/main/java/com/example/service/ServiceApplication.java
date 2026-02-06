package com.example.service;

import com.example.service.entity.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import com.example.service.repository.BookRepository;
import org.springframework.scheduling.annotation.EnableAsync;


@SpringBootApplication
@EnableAsync
public class ServiceApplication {

	private static final Logger logger = LoggerFactory.getLogger(ServiceApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(ServiceApplication.class, args);
	}

	@Bean
	public CommandLineRunner demo(BookRepository repository){
		return (args -> {
			if(repository.count() == 0) {
				repository.save(new Book("1984", "Главный герой, Уинстон Смит, пытается сохранить индивидуальность в мире, где правда постоянно переписывается.", "Джордж Оруэлл"));
				repository.save(new Book("Гордость и предубеждение", "История Элизабет Беннет и мистера Дарси раскрывает темы классового неравенства, гордости и истинных чувств.", "Джейн Остин"));
				repository.save(new Book("Мастер и Маргарита", " Философско-фантастический роман, сочетающий сатиру на советскую действительность, библейские мотивы и мистику.", "Михаил Булгаков"));
			}
			else{
				logger.info("Данные уже были добавлены");
			}
			logger.info("Книги найденные с помощью функции findAll(): ");
			repository.findAll().forEach(book -> {
				logger.info(book.toString());
			});
			logger.info("");

			Book book = repository.findById(2L);
			logger.info("Книга найдена с помощью findById(2L): ");
			logger.info(book.toString());
			logger.info("");

			logger.info("Книга найдена по названию (1984): ");
			repository.findByName("1984").forEach(name1 -> {
				logger.info(name1.toString());
			});
			logger.info("");
		});
	}

}
