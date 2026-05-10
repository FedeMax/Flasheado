package com.fedemax.flasheando.repository;

import com.fedemax.flasheando.entity.Mazo;
import com.fedemax.flasheando.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MazoRepository extends JpaRepository<Mazo, Long> {
    List<Mazo> findByUsuario(Usuario usuario);
}
