package com.org.libraryManagement.repository;

import com.org.libraryManagement.entity.Branch;
import com.org.libraryManagement.utils.InputValidator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BranchRepository {
    private final Map<String, Branch> branchesById = new LinkedHashMap<>();

    public void save(Branch branch) {
        InputValidator.requireNonNull(branch, "branch");
        branchesById.put(branch.getBranchId(), branch);
    }

    public Optional<Branch> findById(String branchId) {
        if (branchId == null || branchId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(branchesById.get(branchId.trim()));
    }

    public List<Branch> findAll() {
        return List.copyOf(new ArrayList<>(branchesById.values()));
    }

    public boolean deleteById(String branchId) {
        if (branchId == null || branchId.isBlank()) {
            return false;
        }
        return branchesById.remove(branchId.trim()) != null;
    }

    public boolean existsById(String branchId) {
        if (branchId == null || branchId.isBlank()) {
            return false;
        }
        return branchesById.containsKey(branchId.trim());
    }
}