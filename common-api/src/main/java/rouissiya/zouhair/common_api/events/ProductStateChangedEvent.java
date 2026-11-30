package rouissiya.zouhair.common_api.events;

import rouissiya.zouhair.common_api.enums.ProductState;

public record ProductStateChangedEvent(String productId, ProductState state) {}
