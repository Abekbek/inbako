package com.sembako.inventori.ui.product;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.sembako.inventori.data.local.entity.Product;
import com.sembako.inventori.data.repository.InventoryRepository;

import java.util.List;


public class ProductViewModel extends AndroidViewModel {

    private final InventoryRepository repository;

    
    private final LiveData<List<Product>> allProducts;

    
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    
    private final LiveData<List<Product>> filteredProducts;

    
    
    

    public ProductViewModel(@NonNull Application application) {
        super(application);
        repository = new InventoryRepository(application);
        allProducts = repository.getAllProducts();

        
        
        filteredProducts = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return repository.getAllProducts();
            } else {
                return repository.searchProducts(query.trim());
            }
        });
    }

    
    
    

    
    public LiveData<List<Product>> getFilteredProducts() {
        return filteredProducts;
    }

    
    public LiveData<List<Product>> getAllProducts() {
        return allProducts;
    }

    
    public LiveData<Product> getProductById(int productId) {
        return repository.getProductById(productId);
    }

    
    
    

    
    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    
    
    

    
    public void insert(Product product) {
        repository.insertProduct(product);
    }

    
    public void update(Product product) {
        repository.updateProduct(product);
    }

    
    public void delete(Product product) {
        repository.deleteProduct(product);
    }
}
