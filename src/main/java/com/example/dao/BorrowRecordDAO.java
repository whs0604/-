package com.example.dao;

import com.example.bean.BorrowRecord;
import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BorrowRecordDAO {

    public int countBorrowingByReaderId(Integer readerId) {
        int count = 0;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM `borrow_record` WHERE `reader_id` = ? AND `status` = 'borrowed'";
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

    public BorrowRecord getReturnedRecord(Integer readerId, Integer bookId) {
        BorrowRecord record = null;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `borrow_record` WHERE `reader_id` = ? AND `book_id` = ? AND `status` = 'returned'";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            ps.setInt(2, bookId);
            rs = ps.executeQuery();
            if (rs.next()) {
                record = new BorrowRecord();
                record.setId(rs.getInt("id"));
                record.setReaderId(rs.getInt("reader_id"));
                record.setBookId(rs.getInt("book_id"));
                record.setAdminId(rs.getInt("admin_id"));
                record.setBorrowTime(rs.getTimestamp("borrow_time"));
                record.setReturnTime(rs.getTimestamp("return_time"));
                record.setStatus(rs.getString("status"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return record;
    }

    public boolean renewBorrow(Integer recordId, Integer adminId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `borrow_record` SET `status` = 'borrowed', `admin_id` = ?, `borrow_time` = NOW(), `return_time` = NULL WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, adminId);
            ps.setInt(2, recordId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean add(BorrowRecord record) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO `borrow_record` (`reader_id`, `book_id`, `admin_id`, `status`) VALUES (?, ?, ?, 'borrowed')";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, record.getReaderId());
            ps.setInt(2, record.getBookId());
            ps.setInt(3, record.getAdminId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public List<BorrowRecord> getByReaderId(int readerId) {
        return listByReaderId(readerId);
    }

    public List<BorrowRecord> listByReaderId(Integer readerId) {
        List<BorrowRecord> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT br.*, r.`name` as reader_name, b.`title` as book_title, a.`real_name` as admin_name " +
                        "FROM `borrow_record` br " +
                        "LEFT JOIN `reader` r ON br.`reader_id` = r.`id` " +
                        "LEFT JOIN `book` b ON br.`book_id` = b.`id` " +
                        "LEFT JOIN `admin` a ON br.`admin_id` = a.`id` " +
                        "WHERE br.`reader_id` = ? " +
                        "ORDER BY br.`borrow_time` DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            rs = ps.executeQuery();
            while (rs.next()) {
                BorrowRecord record = new BorrowRecord();
                record.setId(rs.getInt("id"));
                record.setReaderId(rs.getInt("reader_id"));
                record.setBookId(rs.getInt("book_id"));
                record.setAdminId(rs.getInt("admin_id"));
                record.setBorrowTime(rs.getTimestamp("borrow_time"));
                record.setReturnTime(rs.getTimestamp("return_time"));
                record.setStatus(rs.getString("status"));
                record.setReaderName(rs.getString("reader_name"));
                record.setBookTitle(rs.getString("book_title"));
                record.setAdminName(rs.getString("admin_name"));
                record.setExpectedReturnTime(rs.getTimestamp("due_time"));
                record.setRenewCount(rs.getInt("renew_count"));
                list.add(record);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }

    public List<BorrowRecord> listAll() {
        List<BorrowRecord> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT br.*, r.`name` as reader_name, r.`reader_no`, b.`title` as book_title, a.`real_name` as admin_name " +
                        "FROM `borrow_record` br " +
                        "LEFT JOIN `reader` r ON br.`reader_id` = r.`id` " +
                        "LEFT JOIN `book` b ON br.`book_id` = b.`id` " +
                        "LEFT JOIN `admin` a ON br.`admin_id` = a.`id` " +
                        "ORDER BY br.`borrow_time` DESC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                BorrowRecord record = new BorrowRecord();
                record.setId(rs.getInt("id"));
                record.setReaderId(rs.getInt("reader_id"));
                record.setBookId(rs.getInt("book_id"));
                record.setAdminId(rs.getInt("admin_id"));
                record.setBorrowTime(rs.getTimestamp("borrow_time"));
                record.setReturnTime(rs.getTimestamp("return_time"));
                record.setStatus(rs.getString("status"));
                record.setReaderName(rs.getString("reader_name"));
                record.setReaderNo(rs.getString("reader_no"));
                record.setBookTitle(rs.getString("book_title"));
                record.setAdminName(rs.getString("admin_name"));
                record.setExpectedReturnTime(rs.getTimestamp("due_time"));
                record.setRenewCount(rs.getInt("renew_count"));
                list.add(record);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }

    public BorrowRecord getById(Integer id) {
        BorrowRecord record = null;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT br.*, r.`name` as reader_name, r.`reader_no`, b.`title` as book_title, a.`real_name` as admin_name " +
                        "FROM `borrow_record` br " +
                        "LEFT JOIN `reader` r ON br.`reader_id` = r.`id` " +
                        "LEFT JOIN `book` b ON br.`book_id` = b.`id` " +
                        "LEFT JOIN `admin` a ON br.`admin_id` = a.`id` " +
                        "WHERE br.`id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                record = new BorrowRecord();
                record.setId(rs.getInt("id"));
                record.setReaderId(rs.getInt("reader_id"));
                record.setBookId(rs.getInt("book_id"));
                record.setAdminId(rs.getInt("admin_id"));
                record.setBorrowTime(rs.getTimestamp("borrow_time"));
                record.setReturnTime(rs.getTimestamp("return_time"));
                record.setStatus(rs.getString("status"));
                record.setReaderName(rs.getString("reader_name"));
                record.setReaderNo(rs.getString("reader_no"));
                record.setBookTitle(rs.getString("book_title"));
                record.setAdminName(rs.getString("admin_name"));
                record.setExpectedReturnTime(rs.getTimestamp("due_time"));
                record.setRenewCount(rs.getInt("renew_count"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return record;
    }

    public boolean returnBook(Integer recordId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `borrow_record` SET `status` = 'returned', `return_time` = NOW() WHERE `id` = ? AND `status` = 'borrowed'";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, recordId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean addWithExpected(BorrowRecord record) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            // 先删除该用户对该书的旧记录（避免 UNIQUE 约束冲突）
            String delSql = "DELETE FROM `borrow_record` WHERE `reader_id` = ? AND `book_id` = ?";
            ps = conn.prepareStatement(delSql);
            ps.setInt(1, record.getReaderId());
            ps.setInt(2, record.getBookId());
            ps.executeUpdate();
            ps.close();

            // 插入新借阅记录
            String sql = "INSERT INTO `borrow_record` (`reader_id`, `book_id`, `admin_id`, `status`, `due_time`, `renew_count`) VALUES (?, ?, ?, 'borrowed', DATE_ADD(NOW(), INTERVAL 30 DAY), 0)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, record.getReaderId());
            ps.setInt(2, record.getBookId());
            int adminId = record.getAdminId() != null ? record.getAdminId() : 1;
            ps.setInt(3, adminId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean renewBorrowByReader(Integer recordId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `borrow_record` SET `status` = 'borrowed', `return_time` = NULL, `renew_count` = `renew_count` + 1, `borrow_time` = NOW(), `due_time` = DATE_ADD(NOW(), INTERVAL 30 DAY) WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, recordId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean returnBookByReader(Integer recordId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `borrow_record` SET `status` = 'returned', `return_time` = NOW() WHERE `id` = ? AND `status` = 'borrowed'";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, recordId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public int countBorrowedByReaderId(Integer readerId) {
        int count = 0;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM `borrow_record` WHERE `reader_id` = ? AND `status` = 'borrowed'";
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

    public List<BorrowRecord> listByReaderIdWithStatus(Integer readerId, String status) {
        List<BorrowRecord> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT br.*, r.`name` as reader_name, r.`reader_no`, b.`title` as book_title, a.`real_name` as admin_name " +
                        "FROM `borrow_record` br " +
                        "LEFT JOIN `reader` r ON br.`reader_id` = r.`id` " +
                        "LEFT JOIN `book` b ON br.`book_id` = b.`id` " +
                        "LEFT JOIN `admin` a ON br.`admin_id` = a.`id` " +
                        "WHERE br.`reader_id` = ? AND br.`status` = ? " +
                        "ORDER BY br.`borrow_time` DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, readerId);
            ps.setString(2, status);
            rs = ps.executeQuery();
            while (rs.next()) {
                BorrowRecord record = new BorrowRecord();
                record.setId(rs.getInt("id"));
                record.setReaderId(rs.getInt("reader_id"));
                record.setBookId(rs.getInt("book_id"));
                record.setAdminId(rs.getInt("admin_id"));
                record.setBorrowTime(rs.getTimestamp("borrow_time"));
                record.setReturnTime(rs.getTimestamp("return_time"));
                record.setStatus(rs.getString("status"));
                record.setReaderName(rs.getString("reader_name"));
                record.setReaderNo(rs.getString("reader_no"));
                record.setBookTitle(rs.getString("book_title"));
                record.setAdminName(rs.getString("admin_name"));
                record.setExpectedReturnTime(rs.getTimestamp("due_time"));
                record.setRenewCount(rs.getInt("renew_count"));
                list.add(record);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }

    public boolean hasActiveBorrowOfBook(Integer readerId, Integer bookId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM `borrow_record` WHERE `reader_id` = ? AND `book_id` = ? AND `status` = 'borrowed'";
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
}
