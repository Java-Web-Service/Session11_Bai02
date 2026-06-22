package com.bai02.product;
import com.bai02.entity.Product;
import com.bai02.repository.ProductRepository;
import com.bai02.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    @DisplayName("Kịch bản 1: Thêm số lượng hợp lệ vào sản phẩm hiện có (Happy Path)")
    void testUpdateStock_AddValidQuantity_Success() {
        Product mockProduct = new Product("PROD-001", 10);
        when(productRepository.findById("PROD-001")).thenReturn(Optional.of(mockProduct));
        when(productRepository.save(any(Product.class))).thenReturn(mockProduct);

        int resultStock = productService.updateStock("PROD-001", 5);

        assertThat(resultStock).isEqualTo(15);
        assertThat(mockProduct.getStockQuantity()).isEqualTo(15);
        verify(productRepository, times(1)).save(mockProduct);
    }

    @Test
    @DisplayName("Kịch bản 2: Trừ số lượng hợp lệ từ sản phẩm hiện có (Happy Path)")
    void testUpdateStock_DeductValidQuantity_Success() {
        Product mockProduct = new Product("PROD-001", 10);
        when(productRepository.findById("PROD-001")).thenReturn(Optional.of(mockProduct));
        when(productRepository.save(any(Product.class))).thenReturn(mockProduct);

        int resultStock = productService.updateStock("PROD-001", -4);

        assertThat(resultStock).isEqualTo(6);
        assertThat(mockProduct.getStockQuantity()).isEqualTo(6);
        verify(productRepository, times(1)).save(mockProduct);
    }

    @Test
    @DisplayName("Kịch bản 3: Cố gắng trừ số lượng vượt quá tồn kho hiện có (Unhappy Path)")
    void testUpdateStock_DeductMoreThanAvailable_ThrowsIllegalArgumentException() {
        Product mockProduct = new Product("PROD-001", 5);
        when(productRepository.findById("PROD-001")).thenReturn(Optional.of(mockProduct));

        assertThatThrownBy(() -> productService.updateStock("PROD-001", -10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Resulting stock would be negative");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Kịch bản 4: Cập nhật tồn kho cho sản phẩm không tồn tại (Unhappy Path)")
    void testUpdateStock_ProductNotFound_ThrowsIllegalArgumentException() {
        when(productRepository.findById("NON-EXIST")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock("NON-EXIST", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found with ID: NON-EXIST");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Kịch bản 5: Xác thực phương thức save() được gọi chính xác với dữ liệu đã cập nhật")
    void testUpdateStock_VerifyRepositorySaveInteraction() {
        Product mockProduct = new Product("PROD-999", 100);
        when(productRepository.findById("PROD-999")).thenReturn(Optional.of(mockProduct));
        when(productRepository.save(any(Product.class))).thenReturn(mockProduct);

        productService.updateStock("PROD-999", 50);

        verify(productRepository, times(1)).save(argThat(product ->
                product.getId().equals("PROD-999") && product.getStockQuantity() == 150
        ));
    }
}