// ToolRepository.java
package com.dinef.toolsbackend.tool;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ToolRepository extends JpaRepository<Tool, Long> {
    List<Tool> findByDrawerId(Long drawerId);
}
