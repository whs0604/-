package com.example.dao;
import com.example.bean.Favorite;
import com.example.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class FavoriteDAO {

    public boolean add(Favorite favorite) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO `favorite` (`reader_id`, `book_id`) VALUES (?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, favorite.getReaderId());
            ps.setInt(2, favorite.getBookId());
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
            String sql = "DELETE FROM `favorite` WHERE `id` = ?";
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

    public boolean deleteByReaderAndBook(Integer readerId, Integer bookId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM `favorite` WHERE `reader_id` = ? AND `book_id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            ps.setInt(2, bookId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean exists(Integer readerId, Integer bookId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM `favorite` WHERE `reader_id` = ? AND `book_id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            ps.setInt(2, bookId);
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

    public List<Favorite> listByReaderId(Integer readerId) {
        List<Favorite> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT f.*, b.`title` as book_title, b.`author` as book_author, b.`cover_url` as book_cover_url, b.`category` as book_category " +
                        "FROM `favorite` f " +
                        "LEFT JOIN `book` b ON f.`book_id` = b.`id` " +
                        "WHERE f.`reader_id` = ? " +
                        "ORDER BY f.`create_time` DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Favorite favorite = new Favorite();
                favorite.setId(rs.getInt("id"));
                favorite.setReaderId(rs.getInt("reader_id"));
                favorite.setBookId(rs.getInt("book_id"));
                favorite.setCreateTime(rs.getTimestamp("create_time"));
                favorite.setBookTitle(rs.getString("book_title"));
                favorite.setBookAuthor(rs.getString("book_author"));
                favorite.setBookCoverUrl(rs.getString("book_cover_url"));
                favorite.setBookCategory(rs.getString("book_category"));
                list.add(favorite);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }

    public int countByReaderId(Integer readerId) {
        int count = 0;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM `favorite` WHERE `reader_id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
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
}
