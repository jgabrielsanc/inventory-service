package com.jsanchez.inventory.domain.event;

import java.util.UUID;

public record ProductUpdatedEvent(UUID productId, String name) {

}
