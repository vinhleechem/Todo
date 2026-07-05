package fu.todolist.service;

import fu.todolist.dto.request.LoginRequest;
import fu.todolist.dto.request.RegisterRequest;
import fu.todolist.dto.response.AuthResponse;
import fu.todolist.dto.response.RegisterResponse;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
