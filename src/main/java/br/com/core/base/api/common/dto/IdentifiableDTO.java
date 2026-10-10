package br.com.core.base.api.common.dto;

import java.io.Serializable;

public interface IdentifiableDTO<ID extends Serializable> {
  ID id();
}
