package edu.sufe.dao;
import edu.sufe.bean.UserBean;

import java.util.List;

public interface FriendDao {
    List<UserBean> findAllFriendsByUsername(String username);
    boolean addFriend(String username,String friendUsername);
    boolean deleteFriend(String username,String friendUsername);
}
