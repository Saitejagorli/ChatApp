package com.saicodes.chat_server.controllers;

import com.saicodes.chat_server.dto.UserDto;
import com.saicodes.chat_server.dto.response.SuccessResponse;
import com.saicodes.chat_server.entities.User;
import com.saicodes.chat_server.mappers.UserMapper;
import com.saicodes.chat_server.services.UserService;
import com.saicodes.chat_server.utils.Responses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;
    private final Responses responses;

    @GetMapping("/me")
    public ResponseEntity<SuccessResponse<UserDto>> getUser(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getPrincipal().toString();
        User user = userService.getUserByEmail(email);

        return responses.buildSuccessResponse(HttpStatus.OK,"User data fetched successfully",userMapper.toUserDto(user));

    }

    @GetMapping("/search")
    public ResponseEntity<SuccessResponse<List<UserDto>>> getUsers(@RequestParam(name = "query") String username){

        List<User> users = userService.getUsersByUsername(username);

        return responses.buildSuccessResponse(HttpStatus.OK,"User data fetched successfully",userMapper.toUserDtos(users));

    }
}
