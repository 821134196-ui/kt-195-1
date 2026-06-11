package com.lab.chem.common.domain;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PageQuery {

    private int pageNum = 1;

    private int pageSize = 20;

    private String keyword;

    private String sortBy = "createdAt";

    private String sortDir = "DESC";
}
