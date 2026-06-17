package com.example.dao;
import com.example.bean.BookReview;
import com.example.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BookReviewDAO {

    public boolean add(BookReview review) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO `book_review` (`reader_id`, `book_id`, `rating`, `comment`) VALUES (?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, review.getReaderId());
            ps.setInt(2, review.getBookId());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getComment());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean update(BookReview review) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `book_review` SET `rating` = ?, `comment` = ? WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, review.getRating());
            ps.setString(2, review.getComment());
            ps.setInt(3, review.getId());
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
            String sql = "DELETE FROM `book_review` WHERE `id` = ?";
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

    public List<BookReview> listByBookId(Integer bookId) {
        List<BookReview> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT br.*, r.`name` as reader_name, b.`title` as book_title, b.`author` as book_author " +
                        "FROM `book_review` br " +
                        "LEFT JOIN `reader` r ON br.`reader_id` = r.`id` " +
                        "LEFT JOIN `book` b ON br.`book_id` = b.`id` " +
                        "WHERE br.`book_id` = ? " +
                        "ORDER BY br.`create_time` DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, bookId);
            rs = ps.executeQuery();
            while (rs.next()) {
                BookReview review = new BookReview();
                review.setId(rs.getInt("id"));
                review.setReaderId(rs.getInt("reader_id"));
                review.setBookId(rs.getInt("book_id"));
                review.setRating(rs.getInt("rating"));
                review.setComment(rs.getString("comment"));
                review.setCreateTime(rs.getTimestamp("create_time"));
                review.setReaderName(rs.getString("reader_name"));
                review.setBookTitle(rs.getString("book_title"));
                review.setBookAuthor(rs.getString("book_author"));
                list.add(review);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }

    public List<BookReview> listByReaderId(Integer readerId) {
        List<BookReview> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT br.*, r.`name` as reader_name, b.`title` as book_title, b.`author` as book_author " +
                        "FROM `book_review` br " +
                        "LEFT JOIN `reader` r ON br.`reader_id` = r.`id` " +
                        "LEFT JOIN `book` b ON br.`book_id` = b.`id` " +
                        "WHERE br.`reader_id` = ? " +
                        "ORDER BY br.`create_time` DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            rs = ps.executeQuery();
            while (rs.next()) {
                BookReview review = new BookReview();
                review.setId(rs.getInt("id"));
                review.setReaderId(rs.getInt("reader_id"));
                review.setBookId(rs.getInt("book_id"));
                review.setRating(rs.getInt("rating"));
                review.setComment(rs.getString("comment"));
                review.setCreateTime(rs.getTimestamp("create_time"));
                review.setReaderName(rs.getString("reader_name"));
                review.setBookTitle(rs.getString("book_title"));
                review.setBookAuthor(rs.getString("book_author"));
                list.add(review);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }

    public BookReview getByReaderAndBook(Integer readerId, Integer bookId) {
        BookReview review = null;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT br.*, r.`name` as reader_name, b.`title` as book_title, b.`author` as book_author " +
                        "FROM `book_review` br " +
                        "LEFT JOIN `reader` r ON br.`reader_id` = r.`id` " +
                        "LEFT JOIN `book` b ON br.`book_id` = b.`id` " +
                        "WHERE br.`reader_id` = ? AND br.`book_id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            ps.setInt(2, bookId);
            rs = ps.executeQuery();
            if (rs.next()) {
                review = new BookReview();
                review.setId(rs.getInt("id"));
                review.setReaderId(rs.getInt("reader_id"));
                review.setBookId(rs.getInt("book_id"));
                review.setRating(rs.getInt("rating"));
                review.setComment(rs.getString("comment"));
                review.setCreateTime(rs.getTimestamp("create_time"));
                review.setReaderName(rs.getString("reader_name"));
                review.setBookTitle(rs.getString("book_title"));
                review.setBookAuthor(rs.getString("book_author"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return review;
    }

    public double getAverageRating(Integer bookId) {
        double avg = 0;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COALESCE(AVG(`rating`), 0) FROM `book_review` WHERE `book_id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, bookId);
            rs = ps.executeQuery();
            if (rs.next()) {
                avg = rs.getDouble(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return avg;
    }
}
