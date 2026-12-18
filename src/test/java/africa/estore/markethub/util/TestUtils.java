package africa.estore.markethub.util;

import africa.estore.markethub.dto.request.AddProductRequest;
import africa.estore.markethub.dto.response.ProductResponse;
import africa.estore.markethub.model.Category;
import africa.estore.markethub.model.Product;
import africa.estore.markethub.model.User;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class TestUtils {
    private TestUtils() {}

    public static List<MultipartFile> getTestMediaFiles() {
        try {
            Path grootFile = Path.of("src/main/resources/assets/groot.mp4");
            Path gymShirtFile = Path.of("src/main/resources/assets/gym shirt.webp");
            Path peakMilkTinFile = Path.of("src/main/resources/assets/peak milk (tin).webp");
            Path peakMilkSachetFile = Path.of("src/main/resources/assets/peak milk sachet.webp");
            return List.of(
                    new MockMultipartFile("groot", Files.newInputStream(grootFile)),
                    new MockMultipartFile("gym shirt", Files.newInputStream(gymShirtFile)),
                    new MockMultipartFile("peak milk (tin)", Files.newInputStream(peakMilkTinFile)),
                    new MockMultipartFile("peak milk sachet", Files.newInputStream(peakMilkSachetFile))
            );
        }catch (IOException ex){
            throw new RuntimeException(ex);
        }
    }

    public static List<MockMultipartFile> getTestMediaFilesForUpload() {
        try {
            Path gymShirtFile = Path.of("src/main/resources/assets/gym shirt.webp");
            Path peakMilkTinFile = Path.of("src/main/resources/assets/peak milk (tin).webp");
            return List.of(
                    new MockMultipartFile("productMediaFiles", "gym shirt.webp",
                            "image/webp", Files.readAllBytes(gymShirtFile)),
                    new MockMultipartFile("productMediaFiles", "peak milk (tin).webp",
                            "image/webp", Files.readAllBytes(peakMilkTinFile))
            );
        }catch (IOException ex){
            throw new RuntimeException(ex);
        }
    }

    public static ProductResponse buildTestProductResponse() {
        ProductResponse productResponse = new ProductResponse();
        productResponse.setCategoryName("Gadget");
        productResponse.setCategoryId("cat-1");
        productResponse.setDescription("an iphone 18 pro max");
        productResponse.setPriceKobo(100000L);
        productResponse.setStockQty(10);
        productResponse.setName("mobile phone");
        return productResponse;
    }

    public static Product buildMockTestProduct() {
        Product product = new Product();
        Category category = new Category();
        category.setId("cat-1");
        category.setName("Gadget");
        User vendor = new User();
        vendor.setId("vendor-1");
        product.setCategory(category);
        product.setVendor(vendor);
        product.setDescription("an iphone 18 pro max");
        product.setPriceKobo(100000L);
        product.setStockQty(10);
        product.setName("mobile phone");
        return product;
    }

    public static AddProductRequest buildTestProductRequest() {
        AddProductRequest addProductRequest = new AddProductRequest();
        addProductRequest.setName("mobile phone");
        addProductRequest.setDescription("an iphone 18 pro max");
        addProductRequest.setCategoryId("cat-1");
        addProductRequest.setPriceKobo(100000L);
        addProductRequest.setStockQty(10);
        return addProductRequest;
    }
}
