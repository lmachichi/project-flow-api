package app.catalog.application;

import app.catalog.domain.*;import app.catalog.infrastructure.*;import jakarta.persistence.EntityNotFoundException;import org.springframework.data.domain.*;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import java.time.LocalDateTime;

/** Orchestration des cas de consultation du catalogue. */
@Service @Transactional
public class CatalogService {
    private final GroupRepository groups;private final CategoryRepository categories;private final ProjectRepository projects;
    public CatalogService(GroupRepository g,CategoryRepository c,ProjectRepository p){groups=g;categories=c;projects=p;}
    public Page<Group> groups(Pageable p){return groups.findAll(p).map(GroupEntity::toDomain);}
    public Page<Category> categories(Pageable p){return categories.findAll(p).map(CategoryEntity::toDomain);}
    public Page<Project> projects(String q,Pageable p){var page=q==null||q.isBlank()?projects.findAll(p):projects.search(q,p);return page.map(ProjectEntity::toDomain);}
    public Group group(Long id){return groups.findById(id).orElseThrow(()->missing("Groupe",id)).toDomain();}
    public Category category(Long id){return categories.findById(id).orElseThrow(()->missing("Catégorie",id)).toDomain();}
    public Project project(Long id){return projects.findById(id).orElseThrow(()->missing("Projet",id)).toDomain();}
    public Group createGroup(Long id,String name,String description){return groups.save(GroupEntity.from(id,name,description,now(),now())).toDomain();}
    public Category createCategory(Long id,String name,String description,Long groupId){return categories.save(CategoryEntity.from(id,name,description,now(),now(),groupId)).toDomain();}
    public Project createProject(Long id,String name,String description,Long categoryId){return projects.save(ProjectEntity.from(id,name,description,now(),categoryId,now())).toDomain();}
    public Group updateGroup(Long id,String name,String description){var e=groups.findById(id).orElseThrow(()->missing("Groupe",id));e.update(name,description,now());return e.toDomain();}
    public Category updateCategory(Long id,String name,String description,Long groupId){var e=categories.findById(id).orElseThrow(()->missing("Catégorie",id));e.update(name,description,now(),groupId);return e.toDomain();}
    public Project updateProject(Long id,String name,String description,Long categoryId){var e=projects.findById(id).orElseThrow(()->missing("Projet",id));e.update(name,description,categoryId,now());return e.toDomain();}
    public void deleteGroup(Long id){groups.delete(groups.findById(id).orElseThrow(()->missing("Groupe",id)));}
    public void deleteCategory(Long id){categories.delete(categories.findById(id).orElseThrow(()->missing("Catégorie",id)));}
    public void deleteProject(Long id){projects.delete(projects.findById(id).orElseThrow(()->missing("Projet",id)));}
    private EntityNotFoundException missing(String type,Long id){return new EntityNotFoundException(type+" introuvable: "+id);}
    private String now(){return LocalDateTime.now().toString();}
}
