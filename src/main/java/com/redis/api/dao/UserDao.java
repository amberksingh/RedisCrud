package com.redis.api.dao;

import com.redis.api.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Repository
public class UserDao {

    public static final String KEY = "USER";
    private static final String USER_LIST_KEY = "User_List";   // for opsForList
    private static final String USER_SET_KEY = "User_Set"; // for opsForSet
    private static final String USER_BATCH_SET_KEY = "User_Batch_Set"; // for opsForBatchSet

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    public User save(User user) {
        System.out.println("Inside save");
        redisTemplate.opsForHash().put(KEY, user.getUserId(), user);
        System.out.println("user saved : " + user);
        return user;
    }

    public List<User> saveAll(List<User> users) {
        System.out.println("Inside saveAll");
        for (User user : users) {
            user.setUserId(UUID.randomUUID().toString());
            redisTemplate.opsForHash().put(KEY, user.getUserId(), user);
        }
        System.out.println("Users saved: " + users);
        return users;
    }

    public List<User> saveUsersAsList(List<User> users) {
        System.out.println("Saving user list using opsForList...");
        //redisTemplate.delete(KEY); // optional: clear old list
        for (User user : users) {
            user.setUserId(UUID.randomUUID().toString());
            //redisTemplate.opsForHash().put(KEY, user.getUserId(), user);
        }
        redisTemplate.opsForList().rightPushAll(USER_LIST_KEY, users);
        System.out.println("All users saved to list." + users);
        return users;
    }

    public User get(String userId) {
        System.out.println("Inside get");
        User user = (User) redisTemplate.opsForHash().get(KEY, userId);
        System.out.println("user fetched = " + user);
        return user;
    }

    public Map<Object, Object> findAll() {
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(KEY);
        System.out.println("all entries = " + entries);
        return entries;
    }

    public List<User> findAllOpsList() {
        Long size = redisTemplate.opsForList().size(USER_LIST_KEY);
        if (Objects.isNull(size) || size == 0) {
            System.out.println("Empty list for key :" + USER_LIST_KEY);
            return List.of();
        }
        List<Object> rawList = redisTemplate.opsForList().range(USER_LIST_KEY, 0, size - 1);
        List<User> list = rawList.stream()
                .map(obj -> (List<User>) obj)
                .flatMap(x -> x.stream())
                .toList();

        System.out.println("flatmap cast list : ");
        list.forEach(
                System.out::println
        );
        return list;
//        rawList.stream()
//                .forEach(l -> System.out.println(l));
        //System.out.println("list of Users using opsForList().range = " + rawList);
        //return rawList;
    }

    public void deleteById(String userId) {
        Object o = redisTemplate.opsForHash().delete(KEY, userId);
        System.out.println("deleted object = " + o);
    }

    //SET STUFF
    public Set<User> addUserSet(Set<User> users) {
        System.out.println("Saving user set...");
        for (User user : users) {
            user.setUserId(UUID.randomUUID().toString());
            redisTemplate.opsForSet().add(USER_SET_KEY, user);
        }
        System.out.println("No.of Users saved to set: " + users.size());
        System.out.println("Users added to set:");
        users.forEach(System.out::println);
        return users;
    }

    public Set<User> addAsToArrayVarargs(Set<User> users) {
        System.out.println("Saving user AS A SET...toArray");
        for (User user : users) {
            user.setUserId(UUID.randomUUID().toString());
            //redisTemplate.opsForSet().add(USER_SET_KEY, user);
        }
        Long add = redisTemplate.opsForSet().add(USER_SET_KEY, users.toArray());
        System.out.println("No.of Users saved to addAsSet toArray: " + add);
        System.out.println("Users added to addAsSet toArray:");
        users.forEach(System.out::println);
        return users;
    }

    public Set<User> addAsBatchSet(Set<User> users) {
        System.out.println("Saving user AS A SET...BatchSet");
        for (User user : users) {
            user.setUserId(UUID.randomUUID().toString());
            //redisTemplate.opsForSet().add(USER_SET_KEY, user);
        }
        Long add = redisTemplate.opsForSet().add(USER_BATCH_SET_KEY, users);
        System.out.println("No.of Users saved to BatchSet: " + add);
        System.out.println("Users added to BatchSet:");
        users.forEach(System.out::println);
        return users;
    }

    public Set<User> getAllUsersFromSet() {
        Set<Object> users = redisTemplate.opsForSet().members(USER_SET_KEY);
        Set<User> collect = users.stream()
                .map(obj -> (User) obj)
                .collect(Collectors.toSet());
        System.out.println("Fetched users from set: ");
        collect.forEach(System.out::println);
        return collect;
    }

    public Set<User> getAllUsersFromBatchSet() {
        Set<Object> users = redisTemplate.opsForSet().members(USER_BATCH_SET_KEY);
        Set<User> collect = users.stream()
                .map(obj -> (Set<User>) obj)
                .flatMap(x -> x.stream())
                .collect(Collectors.toSet());
        System.out.println("Fetched flattend users from getAllUsersFromBatchSet: ");
        collect.forEach(System.out::println);
        return collect;
    }

    public Set<Object> fetchBatchSetObject() {
        Set<Object> users = redisTemplate.opsForSet().members(USER_BATCH_SET_KEY);
        System.out.println("fetching batchset without flattening : ");
        users.forEach(System.out::println);
        return users;
    }
}
