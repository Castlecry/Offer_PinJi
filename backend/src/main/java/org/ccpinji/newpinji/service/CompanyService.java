package org.ccpinji.newpinji.service;

import org.ccpinji.newpinji.dao.CompanyDao;
import org.ccpinji.newpinji.dao.CaptchaDao;
import org.ccpinji.newpinji.dao.CompanyInfoDao;
import org.ccpinji.newpinji.dao.JobDao;
import org.ccpinji.newpinji.entity.Company;
import org.ccpinji.newpinji.entity.CompanyInfo;
import org.ccpinji.newpinji.util.JwtUtil;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;

/**
 * 公司服务类
 */
public class CompanyService {
    private CompanyDao companyDao = new CompanyDao();
    private CaptchaDao captchaDao = new CaptchaDao();
    private CompanyInfoDao companyInfoDao = new CompanyInfoDao();
    private JobDao jobDao = new JobDao();
    
    /**
     * 公司登录
     */
    public String login(String name, String password, Integer captchaKey, String captchaCode) {
        // 验证验证码
        if (!captchaDao.verifyCaptcha(captchaKey, captchaCode)) {
            return "验证码错误";
        }
        
        // 查找公司
        Company company = companyDao.findByName(name);
        if (company == null) {
            return "公司不存在";
        }
        
        // 验证密码
        if (!BCrypt.checkpw(password, company.getPassword())) {
            return "密码错误";
        }
        
        // 生成JWT token
        return JwtUtil.generateCompanyToken(company.getCompanyID(), company.getName());
    }
    
    /**
     * 公司注册
     */
    public String register(String name, String password, String rePassword, 
                          Integer captchaKey, String captchaCode) {
        // 验证验证码
        if (!captchaDao.verifyCaptcha(captchaKey, captchaCode)) {
            return "验证码错误";
        }
        
        // 验证密码
        if (!password.equals(rePassword)) {
            return "两次密码不一致";
        }
        
        // 检查公司名称是否已存在
        if (companyDao.isNameExists(name)) {
            return "公司名称已存在";
        }
        
        // 创建公司
        Company company = new Company();
        company.setName(name);
        company.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        
        if (companyDao.createCompany(company)) {
            // 自动创建companyinfo
            CompanyInfo info = new CompanyInfo();
            info.setCompanyId(company.getCompanyID());
            companyInfoDao.createCompanyInfo(info);
            return "注册成功";
        } else {
            return "注册失败";
        }
    }
    
    /**
     * 根据ID获取公司信息
     */
    public Company getCompanyById(Integer companyId) {
        return companyDao.findById(companyId);
    }
    
    /**
     * 根据名称获取公司信息
     */
    public Company getCompanyByName(String name) {
        return companyDao.findByName(name);
    }

    /**
     * 获取所有公司
     */
    public List<Company> getAllCompanies() {
        return companyDao.getAllCompanies();
    }

    /**
     * 删除公司
     */
    public boolean deleteCompanyById(Integer companyId) {
        // 先删除companyinfo
        companyInfoDao.deleteCompanyInfoByCompanyId(companyId);
        // 先删除公司下所有职位
        jobDao.deleteJobsByCompanyId(companyId);
        // 再删除公司
        return companyDao.deleteCompanyById(companyId);
    }

    /**
     * 获取公司信息（companyinfo）
     */
    public CompanyInfo getCompanyInfo(Integer companyId) {
        return companyInfoDao.getCompanyInfoByCompanyId(companyId);
    }

    /**
     * 更新公司信息（companyinfo）
     */
    public boolean updateCompanyInfo(CompanyInfo info) {
        System.out.println(info);
        return companyInfoDao.updateCompanyInfo(info);
    }
} 