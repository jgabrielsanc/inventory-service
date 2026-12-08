package com.jsanchez.inventory.application.port.out;

import com.jsanchez.inventory.domain.event.ProductUpdatedEvent;

public interface UpdateProductEventPublisherPort {
    void publish(ProductUpdatedEvent event);
}
