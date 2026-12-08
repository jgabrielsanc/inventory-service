package com.jsanchez.inventory.infraestructure.config;

import com.jsanchez.inventory.application.port.in.CreateProductUseCase;
import com.jsanchez.inventory.application.port.in.GetProductUseCase;
import com.jsanchez.inventory.application.port.in.UpdateProductUseCase;
import com.jsanchez.inventory.application.port.out.EventPublisherPort;
import com.jsanchez.inventory.application.port.out.LoadProductPort;
import com.jsanchez.inventory.application.port.out.SaveProductPort;
import com.jsanchez.inventory.application.port.out.UpdateProductEventPublisherPort;
import com.jsanchez.inventory.application.service.CreateProductService;
import com.jsanchez.inventory.application.service.GetProductService;
import com.jsanchez.inventory.application.service.UpdateProductService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring {@link Configuration} class responsible for wiring application-layer use cases.
 * <p>
 * Follows the hexagonal architecture principle of keeping application services as plain
 * Java objects (no {@code @Service} annotation). All dependency injection is centralised
 * here, making the wiring explicit and easy to trace.
 * </p>
 */
@Configuration
public class UseCaseConfig {

    /**
     * Creates the {@link CreateProductUseCase} bean backed by {@link CreateProductService}.
     *
     * @param saveProductPort    port for persisting a new product
     * @param eventPublisherPort port for publishing a {@code ProductCreatedEvent}
     * @return a fully wired {@link CreateProductUseCase} instance
     */
    @Bean
    public CreateProductUseCase createProductUseCase(SaveProductPort saveProductPort,
                                                     EventPublisherPort eventPublisherPort) {
        return new CreateProductService(saveProductPort, eventPublisherPort);
    }

    /**
     * Creates the {@link GetProductUseCase} bean backed by {@link GetProductService}.
     *
     * @param loadProductPort port for loading a product by its ID
     * @return a fully wired {@link GetProductUseCase} instance
     */
    @Bean
    public GetProductUseCase getProductUseCase(LoadProductPort loadProductPort) {
        return new GetProductService(loadProductPort);
    }

    /**
     * Creates the {@link UpdateProductUseCase} bean backed by {@link UpdateProductService}.
     *
     * @param loadProductPort                port for loading an existing product by ID
     * @param saveProductPort                port for persisting the updated product
     * @param updateProductEventPublisherPort port for publishing a {@code ProductUpdatedEvent}
     * @return a fully wired {@link UpdateProductUseCase} instance
     */
    @Bean
    public UpdateProductUseCase updateProductUseCase(LoadProductPort loadProductPort,
                                                     SaveProductPort saveProductPort,
                                                     UpdateProductEventPublisherPort updateProductEventPublisherPort) {
        return new UpdateProductService(loadProductPort, saveProductPort, updateProductEventPublisherPort);
    }
}
