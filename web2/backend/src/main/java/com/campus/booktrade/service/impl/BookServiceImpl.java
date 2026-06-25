package com.campus.booktrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.booktrade.common.BizException;
import com.campus.booktrade.dto.BookQueryDTO;
import com.campus.booktrade.dto.BookSaveDTO;
import com.campus.booktrade.dto.StatusDTO;
import com.campus.booktrade.entity.Book;
import com.campus.booktrade.entity.Category;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.mapper.BookMapper;
import com.campus.booktrade.mapper.CategoryMapper;
import com.campus.booktrade.mapper.MessageMapper;
import com.campus.booktrade.mapper.UserMapper;
import com.campus.booktrade.service.BookService;
import com.campus.booktrade.vo.BookCardVO;
import com.campus.booktrade.vo.BookDetailVO;
import com.campus.booktrade.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MessageMapper messageMapper;

    @Value("${upload.path}")
    private String uploadPath;

    private File uploadDir;

    @PostConstruct
    public void init() {
        uploadDir = new File(uploadPath, "covers").getAbsoluteFile();
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
    }

    @Override
    public PageResult<BookCardVO> list(BookQueryDTO query) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        if (query.getCategoryId() != null) {
            wrapper.eq(Book::getCategoryId, query.getCategoryId());
        }
        if (query.getKeyword() != null && !query.getKeyword().trim().isEmpty()) {
            wrapper.like(Book::getTitle, query.getKeyword().trim());
        }
        wrapper.eq(Book::getStatus, 1);
        wrapper.orderByDesc(Book::getCreateTime);

        Page<Book> page = new Page<>(query.getPage(), query.getSize());
        bookMapper.selectPage(page, wrapper);

        List<BookCardVO> records = page.getRecords().stream().map(book -> {
            String categoryName = "";
            if (book.getCategoryId() != null) {
                Category category = categoryMapper.selectById(book.getCategoryId());
                if (category != null) {
                    categoryName = category.getName();
                }
            }
            String sellerName = "";
            if (book.getSellerId() != null) {
                User seller = userMapper.selectById(book.getSellerId());
                if (seller != null) {
                    sellerName = seller.getNickname();
                }
            }
            return BookCardVO.builder()
                    .id(book.getId())
                    .title(book.getTitle())
                    .author(book.getAuthor())
                    .coverImage(book.getCoverImage())
                    .sellingPrice(book.getSellingPrice())
                    .originalPrice(book.getOriginalPrice())
                    .categoryId(book.getCategoryId())
                    .categoryName(categoryName)
                    .sellerName(sellerName)
                    .location(book.getLocation())
                    .status(book.getStatus())
                    .viewCount(book.getViewCount())
                    .createTime(book.getCreateTime())
                    .build();
        }).collect(Collectors.toList());

        return PageResult.of(page, records);
    }

    @Override
    public BookDetailVO detail(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BizException("书籍不存在或已下架");
        }
        // Increment view count
        book.setViewCount(book.getViewCount() == null ? 1 : book.getViewCount() + 1);
        bookMapper.updateById(book);

        String categoryName = "";
        if (book.getCategoryId() != null) {
            Category category = categoryMapper.selectById(book.getCategoryId());
            if (category != null) {
                categoryName = category.getName();
            }
        }

        String sellerName = "";
        String sellerAvatar = "";
        if (book.getSellerId() != null) {
            User seller = userMapper.selectById(book.getSellerId());
            if (seller != null) {
                sellerName = seller.getNickname();
                sellerAvatar = seller.getAvatar();
            }
        }

        return BookDetailVO.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .coverImage(book.getCoverImage())
                .description(book.getDescription())
                .sellingPrice(book.getSellingPrice())
                .originalPrice(book.getOriginalPrice())
                .categoryId(book.getCategoryId())
                .categoryName(categoryName)
                .sellerId(book.getSellerId())
                .sellerName(sellerName)
                .sellerAvatar(sellerAvatar)
                .location(book.getLocation())
                .status(book.getStatus())
                .viewCount(book.getViewCount())
                .createTime(book.getCreateTime())
                .build();
    }

    @Override
    @Transactional
    public void create(Long userId, BookSaveDTO dto, MultipartFile cover) {
        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setCategoryId(dto.getCategoryId());
        book.setDescription(dto.getDescription());
        book.setOriginalPrice(dto.getOriginalPrice());
        book.setSellingPrice(dto.getSellingPrice());
        book.setLocation(dto.getLocation());
        book.setSellerId(userId);
        book.setStatus(1);
        book.setViewCount(0);

        // Handle cover image upload
        if (cover != null && !cover.isEmpty()) {
            String filename = saveCoverFile(cover);
            book.setCoverImage(filename);
        }

        bookMapper.insert(book);
    }

    @Override
    @Transactional
    public void update(Long userId, Long bookId, BookSaveDTO dto, MultipartFile cover) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BizException("书籍不存在");
        }
        if (!book.getSellerId().equals(userId)) {
            throw new BizException("只能修改自己的书籍");
        }

        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setCategoryId(dto.getCategoryId());
        book.setDescription(dto.getDescription());
        book.setOriginalPrice(dto.getOriginalPrice());
        book.setSellingPrice(dto.getSellingPrice());
        book.setLocation(dto.getLocation());

        // Handle cover image upload
        if (cover != null && !cover.isEmpty()) {
            String filename = saveCoverFile(cover);
            book.setCoverImage(filename);
        }

        bookMapper.updateById(book);
    }

    @Override
    public void changeStatus(Long userId, Long bookId, StatusDTO dto) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BizException("书籍不存在");
        }
        if (!book.getSellerId().equals(userId)) {
            throw new BizException("只能修改自己的书籍状态");
        }
        // Owner can only set to 0 (unpublish) or 1 (publish). Status=2 (sold) only via order.
        if (dto.getStatus() != 0 && dto.getStatus() != 1) {
            throw new BizException("无效的状态值");
        }
        if (dto.getStatus().equals(book.getStatus())) {
            throw new BizException("状态未变化");
        }
        // Prevent re-publishing a sold book
        if (book.getStatus() == 2 && dto.getStatus() == 1) {
            throw new BizException("已售出的书籍不能重新发布");
        }
        book.setStatus(dto.getStatus());
        bookMapper.updateById(book);
    }

    @Override
    public PageResult<BookCardVO> myBooks(Long userId, Integer status, Integer pageNum, Integer size) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Book::getSellerId, userId);
        if (status != null) {
            wrapper.eq(Book::getStatus, status);
        }
        wrapper.orderByDesc(Book::getCreateTime);

        Page<Book> page = new Page<>(pageNum, size);
        bookMapper.selectPage(page, wrapper);

        List<BookCardVO> records = page.getRecords().stream().map(book -> {
            String categoryName = "";
            if (book.getCategoryId() != null) {
                Category category = categoryMapper.selectById(book.getCategoryId());
                if (category != null) {
                    categoryName = category.getName();
                }
            }
            String sellerName = "";
            if (book.getSellerId() != null) {
                User seller = userMapper.selectById(book.getSellerId());
                if (seller != null) {
                    sellerName = seller.getNickname();
                }
            }
            return BookCardVO.builder()
                    .id(book.getId())
                    .title(book.getTitle())
                    .author(book.getAuthor())
                    .coverImage(book.getCoverImage())
                    .sellingPrice(book.getSellingPrice())
                    .originalPrice(book.getOriginalPrice())
                    .categoryId(book.getCategoryId())
                    .categoryName(categoryName)
                    .sellerName(sellerName)
                    .location(book.getLocation())
                    .status(book.getStatus())
                    .viewCount(book.getViewCount())
                    .createTime(book.getCreateTime())
                    .build();
        }).collect(Collectors.toList());

        return PageResult.of(page, records);
    }

    // ==================== Admin Methods ====================

    @Override
    public PageResult<BookCardVO> adminList(BookQueryDTO query) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        if (query.getCategoryId() != null) {
            wrapper.eq(Book::getCategoryId, query.getCategoryId());
        }
        if (query.getKeyword() != null && !query.getKeyword().trim().isEmpty()) {
            wrapper.like(Book::getTitle, query.getKeyword().trim());
        }
        wrapper.orderByDesc(Book::getCreateTime);

        Page<Book> page = new Page<>(query.getPage(), query.getSize());
        bookMapper.selectPage(page, wrapper);

        List<BookCardVO> records = page.getRecords().stream().map(book -> {
            String categoryName = "";
            if (book.getCategoryId() != null) {
                Category category = categoryMapper.selectById(book.getCategoryId());
                if (category != null) {
                    categoryName = category.getName();
                }
            }
            String sellerName = "";
            if (book.getSellerId() != null) {
                User seller = userMapper.selectById(book.getSellerId());
                if (seller != null) {
                    sellerName = seller.getNickname();
                }
            }
            return BookCardVO.builder()
                    .id(book.getId())
                    .title(book.getTitle())
                    .author(book.getAuthor())
                    .coverImage(book.getCoverImage())
                    .sellingPrice(book.getSellingPrice())
                    .originalPrice(book.getOriginalPrice())
                    .categoryId(book.getCategoryId())
                    .categoryName(categoryName)
                    .sellerName(sellerName)
                    .location(book.getLocation())
                    .status(book.getStatus())
                    .viewCount(book.getViewCount())
                    .createTime(book.getCreateTime())
                    .build();
        }).collect(Collectors.toList());

        return PageResult.of(page, records);
    }

    @Override
    public void adminChangeStatus(Long bookId, StatusDTO dto) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BizException("书籍不存在");
        }
        book.setStatus(dto.getStatus());
        bookMapper.updateById(book);

        // Send message to seller
        String statusText = dto.getStatus() == 0 ? "已下架" : dto.getStatus() == 1 ? "已发布" : "已售出";
        com.campus.booktrade.entity.Message msg = new com.campus.booktrade.entity.Message();
        msg.setUserId(book.getSellerId());
        msg.setTitle("书籍状态变更通知");
        msg.setContent("您的书籍《" + book.getTitle() + "》" + statusText);
        msg.setType(0);
        msg.setRelatedId(bookId);
        msg.setIsRead(0);
        messageMapper.insert(msg);
    }

    @Override
    @Transactional
    public void adminDelete(Long bookId) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BizException("书籍不存在");
        }
        String bookTitle = book.getTitle();
        Long sellerId = book.getSellerId();

        bookMapper.deleteById(bookId);

        // Send message to seller
        if (sellerId != null) {
            com.campus.booktrade.entity.Message msg = new com.campus.booktrade.entity.Message();
            msg.setUserId(sellerId);
            msg.setTitle("书籍删除通知");
            msg.setContent("您的书籍《" + bookTitle + "》已被管理员删除");
            msg.setType(0);
            msg.setRelatedId(bookId);
            msg.setIsRead(0);
            messageMapper.insert(msg);
        }
    }

    // ==================== Private helpers ====================

    private String saveCoverFile(MultipartFile cover) {
        try {
            String originalName = cover.getOriginalFilename();
            String ext = originalName != null && originalName.contains(".")
                    ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
            String filename = UUID.randomUUID().toString() + ext;
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            cover.transferTo(new File(uploadDir, filename));
            return "/uploads/covers/" + filename;
        } catch (Exception e) {
            throw new BizException("文件上传失败: " + e.getMessage());
        }
    }
}
