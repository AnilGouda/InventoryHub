package com.inventoryhub.entity;

/**
 * Roles drive access control across the API:
 *  - ADMIN:   full access — manage users, warehouses, products, inventory
 *  - MANAGER: manage products and inventory (typically scoped to their warehouse)
 *  - STAFF:   view inventory and record stock movements only
 */
public enum Role {
    ROLE_ADMIN,
    ROLE_MANAGER,
    ROLE_STAFF
}
