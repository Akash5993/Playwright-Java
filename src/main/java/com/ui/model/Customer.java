package com.ui.model;

/**
 * Buyer details for the checkout form.
 * CONCEPT: a Java record - an immutable data carrier with constructor, getters, equals and toString for free.
 */
public record Customer(String firstName, String lastName, String postalCode) {
}
