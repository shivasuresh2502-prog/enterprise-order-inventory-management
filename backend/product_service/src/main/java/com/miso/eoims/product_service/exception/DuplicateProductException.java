
package com.miso.eoims.product_service.exception;

public class DuplicateProductException extends RuntimeException {

    public DuplicateProductException(String sku) {
        super("Product already exists with SKU: " + sku);
    }
}
