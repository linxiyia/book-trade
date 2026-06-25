package com.campus.booktrade.service;

import com.campus.booktrade.entity.Category;
import java.util.List;

public interface CategoryService {
    List<Category> listEnabled();
}
