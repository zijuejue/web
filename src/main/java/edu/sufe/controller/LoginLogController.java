package edu.sufe.controller;

import edu.sufe.bean.LoginLog;
import edu.sufe.bean.UserBean;
import edu.sufe.dao.LoginLogRepository;
import edu.sufe.dao.UserDao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

import java.text.SimpleDateFormat;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
public class LoginLogController {

    // 创建Logger对象，通常使用LoggerFactory.getLogger(当前类名.class)来创建
    private static final Logger logger = LoggerFactory.getLogger(LoginLogController.class);

//     @Autowired
//     private UserDaoImpl userDaoImpl;
    public String formatLoginDate(Date loginDate) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        logger.info(formatter.format(loginDate));
        return formatter.format(loginDate);
    }
    @Autowired
    private LoginLogRepository loginLogRepository;
    private UserDao UserDao;

    @GetMapping("api/me/studyrecord/lastlogin")
    @ResponseBody
    public ResponseEntity<String> getLastLoginDate(@RequestParam String username) {
        List<LoginLog> loginLogs = loginLogRepository.findLoginLogsByUsername(username);
        logger.info(loginLogs.toString());
        if (loginLogs == null || loginLogs.isEmpty()) {
            return ResponseEntity.notFound().build(); // 用户没有登录记录
        }
        if (loginLogs.size() == 1)
        {
            return ResponseEntity.ok(formatLoginDate(loginLogs.get(0).getLoginDate()));
        }
        else
        {
            return ResponseEntity.ok(formatLoginDate(loginLogs.get(loginLogs.size()-2).getLoginDate()));
        }
    }


    @GetMapping("api/me/studyrecord/activedays")
    @ResponseBody
    public int countActiveDays(String username) {
        List<LoginLog> logs = loginLogRepository.findLoginLogsByUsername(username);
        logger.info(logs.toString());
        // 将日期时间转换为日期字符串，忽略时分秒
        Set<String> uniqueDates = logs.stream()
                .map(log -> new SimpleDateFormat("yyyy-MM-dd").format(log.getLoginDate()))
                .collect(Collectors.toSet());
        // 活跃天数即为不同日期的数量
        logger.info("active days count: "+uniqueDates.size());
        return uniqueDates.size();
    }

    @GetMapping("api/me/studyrecord/userlevel")
    @ResponseBody
    public int level(String username){
        logger.info("Current user:"+ username);
        logger.info("finding user level... : ");
        logger.info("find user level: "+ UserDao.findByUserName(username));
        UserBean currentuser = UserDao.findByUserName(username).get(0);
        return currentuser.getLevel();
    }

    @GetMapping("api/me/studyrecord/userexp")
    @ResponseBody
    public int exp(String username){
        logger.info("Current user:"+ username);
        logger.info("finding user exp... : ");
        UserBean currentuser = UserDao.findByUserName(username).get(0);
        return currentuser.getExp();
    }
}