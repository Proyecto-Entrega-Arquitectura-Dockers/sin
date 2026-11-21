package edu.javeriana.sso.sin.repo;

import edu.javeriana.sso.sin.model.ItemInventario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepoInventarioSIN extends JpaRepository<ItemInventario, String> {
}
