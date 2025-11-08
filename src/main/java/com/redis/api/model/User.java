package com.redis.api.model;

import lombok.*;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
//@Getter
//@Setter
//@ToString
@Data
public class User implements Serializable {

    private String userId;
    private String name;
    private String email;
    private String phone;
}
