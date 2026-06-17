package com.example.dao;

import com.example.bean.Reader;
import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ReaderDAO {

    public boolean add(Reader reader) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO `reader` (`reader_no`, `password`, `name`, `gender`, `phone`, `email`, `status`) VALUES (?, ?, ?, ?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, reader.getReaderNo());
            ps.setString(2, reader.getPassword());
            ps.setString(3, reader.getName());
            ps.setString(4, reader.getGender());
            ps.setString(5, reader.getPhone());
            ps.setString(6, reader.getEmail());
            ps.setString(7, reader.getStatus());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.closeAll(null, ps, conn);
        }
    }

    public boolean update(Reader reader) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE `reader` SET `reader_no` = ?, `password` = ?, `name` = ?, `gender` = ?, `phone` = ?, `email` = ?, `status` = ? WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, reader.getReaderNo());
            ps.setString(2, reader.getPassword());
            ps.setString(3, reader.getName());
            ps.setString(4, reader.getGender());
            ps.setString(5, reader.getPhone());
            ps.setString(6, reader.getEmail());
            ps.setString(7, reader.getStatus());
            ps.setInt(8, reader.getId());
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
            String sql = "DELETE FROM `reader` WHERE `id` = ?";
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

    public boolean existsReaderNo(String readerNo) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM `reader` WHERE `reader_no` = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, readerNo);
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

    public List<Reader> list() {
        List<Reader> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `reader` ORDER BY `id` DESC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Reader reader = new Reader();
                reader.setId(rs.getInt("id"));
                reader.setReaderNo(rs.getString("reader_no"));
                reader.setPassword(rs.getString("password"));
                reader.setName(rs.getString("name"));
                reader.setGender(rs.getString("gender"));
                reader.setPhone(rs.getString("phone"));
                reader.setEmail(rs.getString("email"));
                reader.setStatus(rs.getString("status"));
                reader.setCreateTime(rs.getTimestamp("create_time"));
                list.add(reader);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return list;
    }

    public Reader getById(Integer id) {
        Reader reader = null;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `reader` WHERE `id` = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                reader = new Reader();
                reader.setId(rs.getInt("id"));
                reader.setReaderNo(rs.getString("reader_no"));
                reader.setPassword(rs.getString("password"));
                reader.setName(rs.getString("name"));
                reader.setGender(rs.getString("gender"));
                reader.setPhone(rs.getString("phone"));
                reader.setEmail(rs.getString("email"));
                reader.setStatus(rs.getString("status"));
                reader.setCreateTime(rs.getTimestamp("create_time"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return reader;
    }

    public Reader getByReaderNo(String readerNo) {
        Reader reader = null;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `reader` WHERE `reader_no` = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, readerNo);
            rs = ps.executeQuery();
            if (rs.next()) {
                reader = new Reader();
                reader.setId(rs.getInt("id"));
                reader.setReaderNo(rs.getString("reader_no"));
                reader.setPassword(rs.getString("password"));
                reader.setName(rs.getString("name"));
                reader.setGender(rs.getString("gender"));
                reader.setPhone(rs.getString("phone"));
                reader.setEmail(rs.getString("email"));
                reader.setStatus(rs.getString("status"));
                reader.setCreateTime(rs.getTimestamp("create_time"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return reader;
    }

    public Reader login(String readerNo, String password) {
        Reader reader = null;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM `reader` WHERE `reader_no` = ? AND `password` = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, readerNo);
            ps.setString(2, password);
            rs = ps.executeQuery();
            if (rs.next()) {
                reader = new Reader();
                reader.setId(rs.getInt("id"));
                reader.setReaderNo(rs.getString("reader_no"));
                reader.setPassword(rs.getString("password"));
                reader.setName(rs.getString("name"));
                reader.setGender(rs.getString("gender"));
                reader.setPhone(rs.getString("phone"));
                reader.setEmail(rs.getString("email"));
                reader.setStatus(rs.getString("status"));
                reader.setCreateTime(rs.getTimestamp("create_time"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeAll(rs, ps, conn);
        }
        return reader;
    }
}
