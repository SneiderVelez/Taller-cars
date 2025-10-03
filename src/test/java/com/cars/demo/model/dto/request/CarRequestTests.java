package com.cars.demo.model.dto.request;

import com.cars.demo.model.entity.BrandEntity;
import jakarta.validation.*;
import org.junit.jupiter.api.*;
import java.util.Set;
import static org.assertj.core.api.Assertions.*;

class CarRequestTests {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void whenAllFieldsValid_thenNoViolations() {
        // Arrange
        BrandEntity brand = BrandEntity.builder().id(1).nombre("Toyota").build();
        CarRequest request = CarRequest.builder()
                .modelo("Toyota Corolla")
                .descripcion("Un carro confiable")
                .precio(25000)
                .kilometraje(50000)
                .brand(brand)
                .build();

        // Act
        Set<ConstraintViolation<CarRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    void whenModeloIsBlank_thenViolation() {
        // Arrange
        BrandEntity brand = BrandEntity.builder().id(1).nombre("Toyota").build();
        CarRequest request = CarRequest.builder()
                .modelo("")  // Inválido
                .precio(25000)
                .kilometraje(50000)
                .brand(brand)
                .build();

        // Act
        Set<ConstraintViolation<CarRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("modelo es obligatorio");
    }

    @Test
    void whenModeloExceedsMaxLength_thenViolation() {
        // Arrange
        BrandEntity brand = BrandEntity.builder().id(1).nombre("Toyota").build();
        CarRequest request = CarRequest.builder()
                .modelo("Este es un modelo muy largo que supera los 30 caracteres permitidos")  // >30
                .precio(25000)
                .kilometraje(50000)
                .brand(brand)
                .build();

        // Act
        Set<ConstraintViolation<CarRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("modelo");
    }

    @Test
    void whenPrecioIsNull_thenViolation() {
        // Arrange
        BrandEntity brand = BrandEntity.builder().id(1).nombre("Toyota").build();
        CarRequest request = CarRequest.builder()
                .modelo("Toyota")
                .kilometraje(50000)
                .brand(brand)
                .build();  // precio null

        // Act
        Set<ConstraintViolation<CarRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("precio es obligatorio");
    }

    @Test
    void whenKilometrajeIsNegative_thenViolation() {
        // Arrange
        BrandEntity brand = BrandEntity.builder().id(1).nombre("Toyota").build();
        CarRequest request = CarRequest.builder()
                .modelo("Toyota")
                .precio(25000)
                .kilometraje(-1)  // Inválido
                .brand(brand)
                .build();

        // Act
        Set<ConstraintViolation<CarRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("kilometraje no puede ser negativo");
    }

    @Test
    void whenBrandIsNull_thenViolation() {
        // Arrange
        CarRequest request = CarRequest.builder()
                .modelo("Toyota")
                .precio(25000)
                .kilometraje(50000)
                .brand(null)  // Inválido
                .build();

        // Act
        Set<ConstraintViolation<CarRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations).hasSize(1);
        // Asumiendo que hay @NotNull en brand
    }
}
