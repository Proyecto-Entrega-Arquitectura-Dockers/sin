package edu.javeriana.sso.sin.repo;

import edu.javeriana.sso.sin.model.DescuentoAplicado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepoDescuentos extends JpaRepository<DescuentoAplicado, String> {
}
