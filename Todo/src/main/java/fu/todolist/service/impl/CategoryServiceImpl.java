package fu.todolist.service.impl;

import fu.todolist.dto.request.CategoryRequest;
import fu.todolist.dto.response.CategoryResponse;
import fu.todolist.entity.Category;
import fu.todolist.entity.User;
import fu.todolist.exception.exceptions.BadRequestException;
import fu.todolist.exception.exceptions.ResourceNotFoundException;
import fu.todolist.exception.ErrorCode;
import fu.todolist.repository.CategoryRepository;
import fu.todolist.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public List<CategoryResponse> getAllByCurrentUser() {
        Long userId = getCurrentUser().getId();
        return categoryRepository.findByUserId(userId)
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Override
    public CategoryResponse getById(Long id) {
        Long userId = getCurrentUser().getId();
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CATEGORY_NOT_FOUND));
        return CategoryResponse.from(category);
    }

    @Override
    public CategoryResponse create(CategoryRequest request) {
        User currentUser = getCurrentUser();

        if (categoryRepository.existsByNameAndUserId(request.getName(), currentUser.getId())) {
            throw new BadRequestException(ErrorCode.CATEGORY_NAME_DUPLICATED);
        }

        Category category = Category.builder()
                .user(currentUser)
                .name(request.getName())
                .colorCode(request.getColorCode())
                .build();

        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Override
    public CategoryResponse update(Long id, CategoryRequest request) {
        Long userId = getCurrentUser().getId();
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CATEGORY_NOT_FOUND));

        category.setName(request.getName());
        category.setColorCode(request.getColorCode());

        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Override
    public void delete(Long id) {
        Long userId = getCurrentUser().getId();
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CATEGORY_NOT_FOUND));
        categoryRepository.delete(category);
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
