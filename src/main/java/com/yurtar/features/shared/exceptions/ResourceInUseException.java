package com.yurtar.features.shared.exceptions;

public class ResourceInUseException extends RuntimeException {
  public ResourceInUseException(String message) {
    super(message);
  }

  public ResourceInUseException(String resource, Object id, String usedBy) {
    super(String.format("%s with id \"%s\" is used by %s and cannot be deleted.", resource, id, usedBy));
  }
}
