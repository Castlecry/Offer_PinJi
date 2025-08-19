package org.ccpinji.newpinji.dao;

import org.ccpinji.newpinji.entity.CompanyInfo;
import org.ccpinji.newpinji.util.DatabaseUtil;

import java.sql.*;

/**
 * 公司信息数据访问对象
 */
public class CompanyInfoDao {
    /**
     * 创建公司信息
     */
    public boolean createCompanyInfo(CompanyInfo companyInfo) {
        String sql = "INSERT INTO companyinfo (location, phone, email, companyId) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, companyInfo.getLocation());
            stmt.setString(2, companyInfo.getPhone());
            stmt.setString(3, companyInfo.getEmail());
            stmt.setInt(4, companyInfo.getCompanyId());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    companyInfo.setCompanyInfoId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 根据公司ID获取公司信息
     */
    public CompanyInfo getCompanyInfoByCompanyId(Integer companyId) {
        String sql = "SELECT * FROM companyinfo WHERE companyId = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, companyId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToCompanyInfo(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 更新公司信息
     */
    public boolean updateCompanyInfo(CompanyInfo companyInfo) {
        String sql = "UPDATE companyinfo SET location = ?, phone = ?, email = ? WHERE companyId = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, companyInfo.getLocation());
            stmt.setString(2, companyInfo.getPhone());
            stmt.setString(3, companyInfo.getEmail());
            stmt.setInt(4, companyInfo.getCompanyId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 删除公司信息
     */
    public boolean deleteCompanyInfoByCompanyId(Integer companyId) {
        String sql = "DELETE FROM companyinfo WHERE companyId = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, companyId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 将ResultSet映射为CompanyInfo对象
     */
    private CompanyInfo mapResultSetToCompanyInfo(ResultSet rs) throws SQLException {
        CompanyInfo info = new CompanyInfo();
        info.setCompanyInfoId(rs.getInt("companyInfoId"));
        info.setLocation(rs.getString("location"));
        info.setPhone(rs.getString("phone"));
        info.setEmail(rs.getString("email"));
        info.setCompanyId(rs.getInt("companyId"));
        return info;
    }
} 