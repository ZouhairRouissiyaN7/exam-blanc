package rouissiya.zouhair.customer_service.command.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateCustomerCommand(@TargetAggregateIdentifier String id, String name, String address,
                                    String email, String phone) {}
