package com.example.dao;

import com.example.bean.Book;
import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    public List<Book> list(int page, int pageSize) {
        List<Book> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `book` ORDER BY `id` DESC LIMIT ?, ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, (page - 1) * pageSize);
            ps.setInt(2, pageSize);
            rs = ps.executeQuery();
            while (rs.next()) {
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setIsbn(rs.getString("isbn"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setPublisher(rs.getString("publisher"));
                book.setPublishDate(rs.getDate("publish_date"));
                book.setPrice(rs.getBigDecimal("price"));
                book.setStock(rs.getObject("stock") != null ? rs.getInt("stock") : 0);
                book.setStatus(rs.getString("status"));
                book.setCreateTime(rs.getTimestamp("create_time"));
                book.setCoverUrl(rs.getString("cover_url"));
                book.setCategory(rs.getString("category"));
                list.add(book);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }

    public int count() {
        int count = 0;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM `book`";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return count;
    }

    public List<Book> search(String keyword, int page, int pageSize) {
        List<Book> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `book` WHERE `title` LIKE ? OR `author` LIKE ? ORDER BY `id` DESC LIMIT ?, ?";
            ps = conn.prepareStatement(sql);
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setInt(3, (page - 1) * pageSize);
            ps.setInt(4, pageSize);
            rs = ps.executeQuery();
            while (rs.next()) {
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setIsbn(rs.getString("isbn"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setPublisher(rs.getString("publisher"));
                book.setPublishDate(rs.getDate("publish_date"));
                book.setPrice(rs.getBigDecimal("price"));
                book.setStock(rs.getObject("stock") != null ? rs.getInt("stock") : 0);
                book.setStatus(rs.getString("status"));
                book.setCreateTime(rs.getTimestamp("create_time"));
                book.setCoverUrl(rs.getString("cover_url"));
                book.setCategory(rs.getString("category"));
                list.add(book);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }

    public int searchCount(String keyword) {
        int count = 0;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM `book` WHERE `title` LIKE ? OR `author` LIKE ?";
            ps = conn.prepareStatement(sql);
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            rs = ps.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return count;
    }
    
    /**
     * 按分类查询图书数量
     */
    public int countByCategory(String category) {
        int count = 0;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM `book` WHERE `category` = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, category);
            rs = ps.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return count;
    }

    public Book getById(Integer id) {
        Book book = null;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `book` WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                book = new Book();
                book.setId(rs.getInt("id"));
                book.setIsbn(rs.getString("isbn"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setPublisher(rs.getString("publisher"));
                book.setPublishDate(rs.getDate("publish_date"));
                book.setPrice(rs.getBigDecimal("price"));
                book.setStock(rs.getObject("stock") != null ? rs.getInt("stock") : 0);
                book.setStatus(rs.getString("status"));
                book.setCreateTime(rs.getTimestamp("create_time"));
                book.setCoverUrl(rs.getString("cover_url"));
                book.setCategory(rs.getString("category"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return book;
    }

    public boolean updateStock(Integer bookId, int delta) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `book` SET `stock` = `stock` + ? WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, delta);
            ps.setInt(2, bookId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean updateCoverUrl(Integer bookId, String coverUrl) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `book` SET `cover_url` = ? WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, coverUrl);
            ps.setInt(2, bookId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean add(Book book) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `publish_date`, `price`, `stock`, `status`, `cover_url`) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setString(4, book.getPublisher());
            ps.setDate(5, book.getPublishDate());
            ps.setBigDecimal(6, book.getPrice());
            ps.setInt(7, book.getStock());
            ps.setString(8, book.getStatus());
            ps.setString(9, book.getCoverUrl());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean update(Book book) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `book` SET `isbn` = ?, `title` = ?, `author` = ?, `publisher` = ?, `publish_date` = ?, `price` = ?, `stock` = ?, `status` = ?, `cover_url` = ? WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setString(4, book.getPublisher());
            ps.setDate(5, book.getPublishDate());
            ps.setBigDecimal(6, book.getPrice());
            ps.setInt(7, book.getStock());
            ps.setString(8, book.getStatus());
            ps.setString(9, book.getCoverUrl());
            ps.setInt(10, book.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean delete(Integer id) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM `book` WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean existsIsbn(String isbn, Integer excludeId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql;
            if (excludeId == null) {
                sql = "SELECT COUNT(*) FROM `book` WHERE `isbn` = ?";
                ps = conn.prepareStatement(sql);
                ps.setString(1, isbn);
            } else {
                sql = "SELECT COUNT(*) FROM `book` WHERE `isbn` = ? AND `id` != ?";
                ps = conn.prepareStatement(sql);
                ps.setString(1, isbn);
                ps.setInt(2, excludeId);
            }
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return false;
    }
    
    /**
     * 获取热门图书（按借阅次数和浏览次数排序）
     */
    public List<Book> listHot(int limit) {
        List<Book> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `book` WHERE `status` = 'available' " +
                         "ORDER BY COALESCE(`borrow_count`, 0) DESC, COALESCE(`view_count`, 0) DESC " +
                         "LIMIT ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, limit);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(extractBook(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }
    
    /**
     * 获取新书推荐（最近添加的图书）
     */
    public List<Book> listNew(int limit) {
        List<Book> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `book` WHERE `status` = 'available' " +
                         "ORDER BY `create_time` DESC LIMIT ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, limit);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(extractBook(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }
    
    /**
     * 按分类获取图书
     */
    public List<Book> listByCategory(String category, int page, int pageSize) {
        List<Book> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `book` WHERE `category` = ? " +
                         "ORDER BY `id` DESC LIMIT ?, ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, category);
            ps.setInt(2, (page - 1) * pageSize);
            ps.setInt(3, pageSize);
            rs = ps.executeQuery();
            while (rs.next()) {
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setIsbn(rs.getString("isbn"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setPublisher(rs.getString("publisher"));
                book.setPublishDate(rs.getDate("publish_date"));
                book.setPrice(rs.getBigDecimal("price"));
                book.setStock(rs.getObject("stock") != null ? rs.getInt("stock") : 0);
                book.setStatus(rs.getString("status"));
                book.setCreateTime(rs.getTimestamp("create_time"));
                book.setCoverUrl(rs.getString("cover_url"));
                book.setCategory(rs.getString("category"));
                list.add(book);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }
    
    /**
     * 增加浏览次数
     */
    public boolean incrementViewCount(Integer bookId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `book` SET `view_count` = COALESCE(`view_count`, 0) + 1 WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }
    
    /**
     * 增加借阅次数
     */
    public boolean incrementBorrowCount(Integer bookId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `book` SET `borrow_count` = COALESCE(`borrow_count`, 0) + 1 WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }
    
    /**
     * 更新AI生成的摘要
     */
    public boolean updateSummary(Integer bookId, String summary) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `book` SET `summary` = ? WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, summary);
            ps.setInt(2, bookId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }
    
    /**
     * 更新分类
     */
    public boolean updateCategory(Integer bookId, String category) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `book` SET `category` = ? WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, category);
            ps.setInt(2, bookId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }
    
    /**
     * 获取所有分类
     */
    public List<String> listCategories() {
        List<String> categories = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT DISTINCT `category` FROM `book` WHERE `category` IS NOT NULL ORDER BY `category`";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return categories;
    }

    /**
     * 获取所有图书（用于统计）
     */
    public List<Book> listAll() {
        List<Book> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `book` ORDER BY `id`";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setIsbn(rs.getString("isbn"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setPublisher(rs.getString("publisher"));
                book.setPublishDate(rs.getDate("publish_date"));
                book.setPrice(rs.getBigDecimal("price"));
                book.setStock(rs.getObject("stock") != null ? rs.getInt("stock") : 0);
                book.setStatus(rs.getString("status"));
                book.setCreateTime(rs.getTimestamp("create_time"));
                book.setCoverUrl(rs.getString("cover_url"));
                book.setCategory(rs.getString("category"));
                book.setViewCount(rs.getObject("view_count") != null ? rs.getInt("view_count") : 0);
                book.setBorrowCount(rs.getObject("borrow_count") != null ? rs.getInt("borrow_count") : 0);
                book.setRating(rs.getObject("rating") != null ? rs.getDouble("rating") : 0.0);
                book.setSummary(rs.getString("summary"));
                list.add(book);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }
    
    /**
     * 获取随机图书推荐
     */
    public List<Book> listRandom(int limit) {
        List<Book> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `book` WHERE `status` = 'available' ORDER BY RAND() LIMIT ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, limit);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(extractBook(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }
    
    /**
     * 提取Book对象的公共方法
     */
    private Book extractBook(ResultSet rs) throws Exception {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setPublisher(rs.getString("publisher"));
        book.setPublishDate(rs.getDate("publish_date"));
        book.setPrice(rs.getBigDecimal("price"));
        book.setStock(rs.getObject("stock") != null ? rs.getInt("stock") : 0);
        book.setStatus(rs.getString("status"));
        book.setCreateTime(rs.getTimestamp("create_time"));
        book.setCoverUrl(rs.getString("cover_url"));
        book.setCategory(rs.getString("category"));
        book.setViewCount(rs.getObject("view_count") != null ? rs.getInt("view_count") : 0);
        book.setBorrowCount(rs.getObject("borrow_count") != null ? rs.getInt("borrow_count") : 0);
        book.setRating(rs.getObject("rating") != null ? rs.getDouble("rating") : 0.0);
        book.setSummary(rs.getString("summary"));
        return book;
    }
}
