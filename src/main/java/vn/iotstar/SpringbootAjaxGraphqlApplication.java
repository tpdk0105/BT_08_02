package vn.iotstar;

import java.util.Date;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import vn.iotstar.config.StorageProperties;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.service.IStorageService;

@SpringBootApplication
@EnableConfigurationProperties(StorageProperties.class)
public class SpringbootAjaxGraphqlApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringbootAjaxGraphqlApplication.class, args);
    }

    @Bean
    CommandLineRunner init(
            IStorageService storageService,
            CategoryRepository categoryRepository,
            ProductRepository productRepository) {
        return args -> {
            storageService.init();

            // Tạo dữ liệu mẫu lần đầu nếu DB còn trống để dễ test trang Home & phân trang
            if (categoryRepository.count() == 0) {
                Category phone = categoryRepository.save(new Category(null, "Điện thoại", null, null));
                Category laptop = categoryRepository.save(new Category(null, "Laptop", null, null));
                Category accessory = categoryRepository.save(new Category(null, "Phụ kiện", null, null));

                productRepository.save(new Product(null, "Tai nghe Bluetooth Pro", 50, 450000, null, "Tai nghe chống ồn chủ động", 5, new Date(), (short) 1, accessory));
                productRepository.save(new Product(null, "Sạc nhanh 65W GaN", 80, 320000, null, "Củ sạc nhanh đa cổng", 0, new Date(), (short) 1, accessory));
                productRepository.save(new Product(null, "Điện thoại Oppo A6", 40, 8000000, null, "Smartphone màn hình lớn pin trâu", 5, new Date(), (short) 1, phone));
                productRepository.save(new Product(null, "iPhone 16 Pro Max", 25, 32990000, null, "Flagship Apple chip A18 Pro", 2, new Date(), (short) 1, phone));
                productRepository.save(new Product(null, "Laptop Asus Vivobook 15", 15, 14500000, null, "Laptop văn phòng mỏng nhẹ", 8, new Date(), (short) 1, laptop));
                productRepository.save(new Product(null, "MacBook Air M3", 12, 27990000, null, "Laptop Apple chip M3 siêu mượt", 3, new Date(), (short) 1, laptop));
            }
        };
    }
}
