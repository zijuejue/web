package edu.sufe.dao;

import edu.sufe.bean.ActionBean;

import java.util.List;

public interface ActionDao {
    List<ActionBean> findAllActionByUserName(String username);
    List<ActionBean> findAllActionByUserNameAndType(String username, String type);
    boolean addAction(ActionBean action);
}
