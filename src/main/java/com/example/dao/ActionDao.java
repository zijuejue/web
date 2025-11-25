package com.example.dao;

import com.example.bean.ActionBean;

import java.util.List;

public interface ActionDao {
    List<ActionBean> findAllActionByUserName(String username);
    List<ActionBean> findAllActionByUserNameAndType(String username, String type);
    boolean addAction(ActionBean action);
}
