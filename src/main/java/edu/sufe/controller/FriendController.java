package edu.sufe.controller;

import edu.sufe.bean.UserBean;
import edu.sufe.dao.FriendDaoImpl;
import edu.sufe.dao.UserDaoImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class FriendController {
    private static final Logger LOG = LoggerFactory.getLogger(ForwardController.class);
    @Autowired
    private FriendDaoImpl friendDaoImpl;
    @Autowired
    private UserDaoImpl userDaoImpl;

    @RequestMapping(value = "api/friends",method = RequestMethod.GET)
    @ResponseBody
    public List<UserBean> findAll(@RequestParam("username") String username){
        List<UserBean> list = friendDaoImpl.findAllFriendsByUsername(username);
        for (UserBean user : list) {
            LOG.info(user.getUsername()+"   ID: "+user.getId()+"   Experience: "+user.getExp()+"  Level:  "+user.getLevel());
        }
        return list;
    }


    @RequestMapping(value = "api/addFriends",method = RequestMethod.POST)
    @ResponseBody
    public boolean addFriend(@RequestParam("username") String username , @RequestParam("friend") String friend){
        List<UserBean> users = userDaoImpl.findByUserName(friend);
        if(users.isEmpty()) return  false;
        LOG.info("add friend "+friend);
        return friendDaoImpl.addFriend(username,friend);
    }

    @RequestMapping(value = "api/deleteFriends",method = RequestMethod.POST)
    @ResponseBody
    public boolean deleteFriend(@RequestParam("username") String username , @RequestParam("friend") String friend){
        List<UserBean> users = userDaoImpl.findByUserName(friend);
        if(users.isEmpty()) return  false;
        LOG.info("delete friend "+friend);
        return friendDaoImpl.deleteFriend(username,friend);
    }
}
