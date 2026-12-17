package app.catalog.api;

import app.catalog.application.CatalogService;
import app.catalog.domain.Category;import app.catalog.domain.Group;import app.catalog.domain.Project;
import jakarta.validation.Valid;import jakarta.validation.constraints.NotBlank;import jakarta.validation.constraints.NotNull;import org.springframework.data.domain.Page;import org.springframework.data.domain.Pageable;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;

/** Endpoints REST en lecture du catalogue de projets. */
@RestController @RequestMapping("/api/v1")
public class CatalogController {
    private final CatalogService service;public CatalogController(CatalogService service){this.service=service;}
    @GetMapping("/groups") Page<Group> groups(Pageable p){return service.groups(p);}
    @GetMapping("/groups/{id}") Group group(@PathVariable Long id){return service.group(id);}
    @PostMapping("/groups") @ResponseStatus(HttpStatus.CREATED) Group createGroup(@Valid @RequestBody GroupRequest r){return service.createGroup(r.id(),r.name(),r.description());}
    @PutMapping("/groups/{id}") Group updateGroup(@PathVariable Long id,@Valid @RequestBody GroupRequest r){return service.updateGroup(id,r.name(),r.description());}
    @DeleteMapping("/groups/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void deleteGroup(@PathVariable Long id){service.deleteGroup(id);}
    @GetMapping("/categories") Page<Category> categories(Pageable p){return service.categories(p);}
    @GetMapping("/categories/{id}") Category category(@PathVariable Long id){return service.category(id);}
    @PostMapping("/categories") @ResponseStatus(HttpStatus.CREATED) Category createCategory(@Valid @RequestBody CategoryRequest r){return service.createCategory(r.id(),r.name(),r.description(),r.groupId());}
    @PutMapping("/categories/{id}") Category updateCategory(@PathVariable Long id,@Valid @RequestBody CategoryRequest r){return service.updateCategory(id,r.name(),r.description(),r.groupId());}
    @DeleteMapping("/categories/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void deleteCategory(@PathVariable Long id){service.deleteCategory(id);}
    @GetMapping("/projects") Page<Project> projects(@RequestParam(required=false)String search,Pageable p){return service.projects(search,p);}
    @GetMapping("/projects/{id}") Project project(@PathVariable Long id){return service.project(id);}
    @PostMapping("/projects") @ResponseStatus(HttpStatus.CREATED) Project createProject(@Valid @RequestBody ProjectRequest r){return service.createProject(r.id(),r.name(),r.description(),r.categoryId());}
    @PutMapping("/projects/{id}") Project updateProject(@PathVariable Long id,@Valid @RequestBody ProjectRequest r){return service.updateProject(id,r.name(),r.description(),r.categoryId());}
    @DeleteMapping("/projects/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void deleteProject(@PathVariable Long id){service.deleteProject(id);}
    public record GroupRequest(@NotNull Long id,@NotBlank String name,String description){}
    public record CategoryRequest(@NotNull Long id,@NotBlank String name,String description,Long groupId){}
    public record ProjectRequest(@NotNull Long id,@NotBlank String name,String description,Long categoryId){}
}
