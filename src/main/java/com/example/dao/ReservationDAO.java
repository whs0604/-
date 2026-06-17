package com.example.dao;
import com.example.bean.Reservation;
import com.example.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

        public boolean add(Reservation reservation) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO `reservation` (`reader_id`, `book_id`, `status`) VALUES (?, ?, 'pending')";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, reservation.getReaderId());
            ps.setInt(2, reservation.getBookId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean updateStatus(Integer id, String status) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `reservation` SET `status` = ? WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean cancel(Integer id) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `reservation` SET `status` = 'cancelled' WHERE `id` = ?";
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

    public boolean complete(Integer id) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `reservation` SET `status` = 'confirmed' WHERE `id` = ?";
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

    public boolean setReady(Integer id) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `reservation` SET `status` = 'confirmed' WHERE `id` = ?";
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

    public List<Reservation> listByReaderId(Integer readerId) {
        List<Reservation> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT rv.*, b.`title` as book_title, b.`author` as book_author " +
                        "FROM `reservation` rv " +
                        "LEFT JOIN `book` b ON rv.`book_id` = b.`id` " +
                        "WHERE rv.`reader_id` = ? " +
                        "ORDER BY rv.`request_time` DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Reservation reservation = new Reservation();
                reservation.setId(rs.getInt("id"));
                reservation.setReaderId(rs.getInt("reader_id"));
                reservation.setBookId(rs.getInt("book_id"));
                reservation.setStatus(rs.getString("status"));
                reservation.setRequestTime(rs.getTimestamp("request_time"));
                reservation.setBookTitle(rs.getString("book_title"));
                reservation.setBookAuthor(rs.getString("book_author"));
                list.add(reservation);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }

    public List<Reservation> listByBookId(Integer bookId) {
        List<Reservation> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT rv.*, r.`name` as reader_name, b.`title` as book_title, b.`author` as book_author " +
                        "FROM `reservation` rv " +
                        "LEFT JOIN `reader` r ON rv.`reader_id` = r.`id` " +
                        "LEFT JOIN `book` b ON rv.`book_id` = b.`id` " +
                        "WHERE rv.`book_id` = ? " +
                        "ORDER BY rv.`request_time` DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, bookId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Reservation reservation = new Reservation();
                reservation.setId(rs.getInt("id"));
                reservation.setReaderId(rs.getInt("reader_id"));
                reservation.setBookId(rs.getInt("book_id"));
                reservation.setStatus(rs.getString("status"));
                reservation.setRequestTime(rs.getTimestamp("request_time"));
                reservation.setReaderName(rs.getString("reader_name"));
                reservation.setBookTitle(rs.getString("book_title"));
                reservation.setBookAuthor(rs.getString("book_author"));
                list.add(reservation);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }

    public Reservation getById(Integer id) {
        Reservation reservation = null;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT rv.*, r.`name` as reader_name, b.`title` as book_title, b.`author` as book_author " +
                        "FROM `reservation` rv " +
                        "LEFT JOIN `reader` r ON rv.`reader_id` = r.`id` " +
                        "LEFT JOIN `book` b ON rv.`book_id` = b.`id` " +
                        "WHERE rv.`id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                reservation = new Reservation();
                reservation.setId(rs.getInt("id"));
                reservation.setReaderId(rs.getInt("reader_id"));
                reservation.setBookId(rs.getInt("book_id"));
                reservation.setStatus(rs.getString("status"));
                reservation.setRequestTime(rs.getTimestamp("request_time"));
                reservation.setReaderName(rs.getString("reader_name"));
                reservation.setBookTitle(rs.getString("book_title"));
                reservation.setBookAuthor(rs.getString("book_author"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return reservation;
    }

    public Reservation getWaitingByReaderAndBook(Integer readerId, Integer bookId) {
        Reservation reservation = null;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT rv.*, r.`name` as reader_name, b.`title` as book_title, b.`author` as book_author " +
                        "FROM `reservation` rv " +
                        "LEFT JOIN `reader` r ON rv.`reader_id` = r.`id` " +
                        "LEFT JOIN `book` b ON rv.`book_id` = b.`id` " +
                        "WHERE rv.`reader_id` = ? AND rv.`book_id` = ? AND rv.`status` = 'pending'";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            ps.setInt(2, bookId);
            rs = ps.executeQuery();
            if (rs.next()) {
                reservation = new Reservation();
                reservation.setId(rs.getInt("id"));
                reservation.setReaderId(rs.getInt("reader_id"));
                reservation.setBookId(rs.getInt("book_id"));
                reservation.setStatus(rs.getString("status"));
                reservation.setRequestTime(rs.getTimestamp("request_time"));
                reservation.setReaderName(rs.getString("reader_name"));
                reservation.setBookTitle(rs.getString("book_title"));
                reservation.setBookAuthor(rs.getString("book_author"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return reservation;
    }

    public List<Reservation> listAll() {
        List<Reservation> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT rv.*, r.`name` as reader_name, r.`reader_no` as reader_no, b.`title` as book_title, b.`author` as book_author " +
                        "FROM `reservation` rv " +
                        "LEFT JOIN `reader` r ON rv.`reader_id` = r.`id` " +
                        "LEFT JOIN `book` b ON rv.`book_id` = b.`id` " +
                        "ORDER BY rv.`request_time` DESC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Reservation reservation = new Reservation();
                reservation.setId(rs.getInt("id"));
                reservation.setReaderId(rs.getInt("reader_id"));
                reservation.setBookId(rs.getInt("book_id"));
                reservation.setStatus(rs.getString("status"));
                reservation.setRequestTime(rs.getTimestamp("request_time"));
                reservation.setReaderName(rs.getString("reader_name"));
                reservation.setBookTitle(rs.getString("book_title"));
                reservation.setBookAuthor(rs.getString("book_author"));
                list.add(reservation);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }

    public List<Reservation> listByStatus(String status) {
        List<Reservation> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT rv.*, r.`name` as reader_name, b.`title` as book_title, b.`author` as book_author " +
                        "FROM `reservation` rv " +
                        "LEFT JOIN `reader` r ON rv.`reader_id` = r.`id` " +
                        "LEFT JOIN `book` b ON rv.`book_id` = b.`id` " +
                        "WHERE rv.`status` = ? " +
                        "ORDER BY rv.`request_time` DESC";
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            rs = ps.executeQuery();
            while (rs.next()) {
                Reservation reservation = new Reservation();
                reservation.setId(rs.getInt("id"));
                reservation.setReaderId(rs.getInt("reader_id"));
                reservation.setBookId(rs.getInt("book_id"));
                reservation.setStatus(rs.getString("status"));
                reservation.setRequestTime(rs.getTimestamp("request_time"));
                reservation.setReaderName(rs.getString("reader_name"));
                reservation.setBookTitle(rs.getString("book_title"));
                reservation.setBookAuthor(rs.getString("book_author"));
                list.add(reservation);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }

    public int countWaitingByReaderId(Integer readerId) {
        int count = 0;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM `reservation` WHERE `reader_id` = ? AND `status` = 'pending'";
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
