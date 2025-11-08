package com.redis.api.controller;

import com.redis.api.dao.UserDao;
import com.redis.api.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/redis/crud")
public class Controller {

    @Autowired
    UserDao userDao;

    @GetMapping("/dummy")
    public String dummy() {
        System.out.println("dummy..redis crud");
        return "dummy..redis crud";
    }

    // create user
    @PostMapping("/addUser")
    public User createUser(@RequestBody User user) {
        user.setUserId(UUID.randomUUID().toString());
        return userDao.save(user);
    }

    // create users
    @PostMapping("/addMultipleUsers")
    public List<User> createMultipleUsers(@RequestBody List<User> users) {
        //user.setUserId(UUID.randomUUID().toString());
        return userDao.saveAll(users);
    }

    // create users
    @PostMapping("/saveOpsList")
    public List<User> createUsersList(@RequestBody List<User> users) {
        //user.setUserId(UUID.randomUUID().toString());
        return userDao.saveUsersAsList(users);
    }

    //get single user
    @GetMapping("/getUser/{userId}")
    public User getUser(@PathVariable("userId") String userId) {

        return userDao.get(userId);
    }

    //find all
    @GetMapping("/getAllUsers")
    public List<User> getAll() {
        Map<Object, Object> all = userDao.findAll();
        Collection<Object> values = all.values();
        List<User> collect = values.stream().map(value -> (User) value).collect(Collectors.toList());
        return collect;
    }

    @GetMapping("/getAllUsersForList")
    public List<User> getAllUsersForList() {
        return userDao.findAllOpsList();
    }

    //delete  user
    @DeleteMapping("/deleteById/{userId}")
    public void deleteUser(@PathVariable String userId) {

        userDao.deleteById(userId);
    }

    //SET STUFF
    @PostMapping("/set/add")
    public Set<User> addSingleUserToSet(@RequestBody Set<User> users) {

        return userDao.addUserSet(users);
    }

    @PostMapping("/set/addAsSet")
    public Set<User> addAsToArrayVarargs(@RequestBody Set<User> users) {

        return userDao.addAsToArrayVarargs(users);
    }

    @PostMapping("/set/addAsBatchSet")
    public Set<User> addAsBatchSet(@RequestBody Set<User> users) {

        return userDao.addAsBatchSet(users);
    }

    @GetMapping("/set/fetch")
    public Set<User> getAllUsersFromSet() {

        return userDao.getAllUsersFromSet();
    }

    @GetMapping("/set/fetchBatchSet")
    public Set<User> getAllUsersFromBatchSet() {

        return userDao.getAllUsersFromBatchSet();
    }

    @GetMapping("/set/fetchBatchSetObject")
    public Set<Object> fetchBatchSetObject() {

        return userDao.fetchBatchSetObject();
    }
}
