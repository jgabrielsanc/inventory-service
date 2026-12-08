package com.jsanchez.inventory.application.service;

import com.jsanchez.inventory.application.port.in.UpdateProductUseCase;
import com.jsanchez.inventory.application.port.out.LoadProductPort;
import com.jsanchez.inventory.application.port.out.SaveProductPort;
import com.jsanchez.inventory.application.port.out.UpdateProductEventPublisherPort;
import com.jsanchez.inventory.domain.event.ProductUpdatedEvent;
import com.jsanchez.inventory.domain.model.Product;
import lombok.extern.slf4j.Slf4j;

import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Application service that implements the {@link UpdateProductUseCase}.
 * <p>
 * Orchestrates the update of an existing product by loading it from the repository,
 * applying the new field values, persisting the changes, and publishing a
 * {@link ProductUpdatedEvent} for downstream consumers.
 * </p>
 * <p>
 * This class is a plain Java object with no framework annotations; it is wired
 * as a Spring bean exclusively through {@code UseCaseConfig}.
 * </p>
 */
@Slf4j
public class UpdateProductService implements UpdateProductUseCase {

    private final LoadProductPort loadProductPort;
    private final SaveProductPort saveProductPort;
    private final UpdateProductEventPublisherPort eventPublisherPort;

    /**
     * Constructs an {@code UpdateProductService} with the required port dependencies.
     *
     * @param loadProductPort    port for loading an existing product by ID
     * @param saveProductPort    port for persisting the updated product
     * @param eventPublisherPort port for publishing the {@link ProductUpdatedEvent}
     */
    public UpdateProductService(LoadProductPort loadProductPort,
                                SaveProductPort saveProductPort,
                                UpdateProductEventPublisherPort eventPublisherPort) {
        this.loadProductPort = loadProductPort;
        this.saveProductPort = saveProductPort;
        this.eventPublisherPort = eventPublisherPort;
    }

    /**
     * Updates the name and quantity of an existing product.
     * <p>
     * Loads the product identified by {@code id}, applies the name and quantity
     * from the provided {@code product}, saves the result, and publishes a
     * {@link ProductUpdatedEvent}.
     * </p>
     *
     * @param id      the unique identifier of the product to update
     * @param product a {@link Product} carrying the new {@code name} and {@code quantity} values
     * @return the updated {@link Product} with its original ID preserved
     * @throws NoSuchElementException if no product exists with the given {@code id}
     */
    @Override
    public Product updateProduct(UUID id, Product product) {
        Product existing = loadProductPort.loadById(id)
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + id));
        existing.setName(product.getName());
        existing.setQuantity(product.getQuantity());
        saveProductPort.save(existing);
        eventPublisherPort.publish(new ProductUpdatedEvent(id, existing.getName()));
        return existing;
    }
}
