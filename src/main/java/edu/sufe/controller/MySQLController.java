package edu.sufe.controller;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import edu.sufe.dao.UserDaoImpl;
import edu.sufe.bean.UserBean;

import java.util.ArrayList;
import java.util.List;

@RestController
@Tag(name="MYSQL测试接口",description = "用来测试数据库的接口")
public class MySQLController {
    // 创建Logger对象，通常使用LoggerFactory.getLogger(当前类名.class)来创建
    private static final Logger logger = LoggerFactory.getLogger(MySQLController.class);
    @Autowired
    private UserDaoImpl userDaoImpl;

    /**接口：/all
     * 查询数据库中所有的用户名密码
     * @return 数据库密码
     */
    @RequestMapping(value = "/all",method = RequestMethod.GET)
    @Operation(summary = "查询数据库中所有的用户名密码")
    public String findAll(){
        List<UserBean> list = userDaoImpl.findAll();
        List<String> res=new ArrayList<>();
        int count=0;
        for (UserBean user : list) {
            count++;
            String message="第"+count+"个 用户名："+user.getUsername()+" 密码："+user.getPassword();
            logger.info(message);
            res.add(message+"</br>");
        }

        return "查询所有用户名和密码</br>"+res;
    }

    @RequestMapping(value = "add",method = RequestMethod.GET)
    public String add(UserBean user){//@ModelAttribute("user") User user
        user.setUsername("海龟");
        user.setPassword("21");
        logger.info(user.getUsername()+"接收参数.....");
        boolean flag = userDaoImpl.addUser(user);
        logger.info("......"+flag+".....");
        return "添加";
    }

    @RequestMapping(value = "/del",method = RequestMethod.GET)
    public String deleteByUser(String name){
        name = "海龟";
        boolean flag = userDaoImpl.deleteByUserName(name);
        logger.info("flag:"+flag);
        return "根据name删除";
    }

    @RequestMapping(value = "/update",method = RequestMethod.GET)
    public String update(String name,String password){
        //指定名字
        name = "wangxingzi";
        //要修改的age
        password = "password very big";
        logger.info("修改是否成功："+userDaoImpl.updateByUserName(name,password));
        return "修改数据1";
    }

}
