package com.example.wheredidiputit.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.wheredidiputit.data.entity.Item;

import java.util.List;


@Dao
public interface ItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Item item);
    
    @Update
    void update(Item item);
    
    @Delete
    void delete(Item item);
    
    @Query("DELETE FROM items WHERE id = :itemId")
    void deleteById(long itemId);

    @Query("SELECT * FROM items WHERE id = :itemId")
    LiveData<Item> getItemById(long itemId);

    @Query("SELECT * FROM items ORDER BY name ASC")
    LiveData<List<Item>> getAllItems();

    @Query("SELECT * FROM items WHERE locationId = :locationId ORDER BY name ASC")
    LiveData<List<Item>> getItemsByLocation(long locationId);


    @Query("SELECT * FROM items WHERE " +
           "name LIKE '%' || :query || '%' OR " +
           "description LIKE '%' || :query || '%' " +
           "ORDER BY name ASC")
    LiveData<List<Item>> searchItems(String query);

    @Query("SELECT * FROM items WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    LiveData<List<Item>> searchItemsByName(String query);

    @Query("SELECT * FROM items WHERE description LIKE '%' || :query || '%' ORDER BY name ASC")
    LiveData<List<Item>> searchItemsByDescription(String query);

    // Получение вещей с информацией о местоположении
    @Query("SELECT i.*, l.name as locationName " +
           "FROM items i " +
           "INNER JOIN locations l ON i.locationId = l.id " +
           "WHERE i.name LIKE '%' || :query || '%' OR i.description LIKE '%' || :query || '%' " +
           "ORDER BY i.name ASC")
    LiveData<List<ItemWithLocation>> searchItemsWithLocation(String query);

    // Проверка существования вещи
    @Query("SELECT COUNT(*) FROM items WHERE id = :itemId")
    int itemExists(long itemId);

    // Подсчет количества вещей в месте
    @Query("SELECT COUNT(*) FROM items WHERE locationId = :locationId")
    int getItemsCountInLocation(long locationId);

    // Получение вещей с количеством больше определенного
    @Query("SELECT * FROM items WHERE quantity > :minQuantity ORDER BY name ASC")
    LiveData<List<Item>> getItemsWithQuantityGreaterThan(int minQuantity);

    // Обновление местоположения вещи
    @Query("UPDATE items SET locationId = :newLocationId WHERE id = :itemId")
    void updateItemLocation(long itemId, long newLocationId);

    // Получение всех вещей в иерархии мест (включая поддерево)
    @Query("SELECT i.* FROM items i " +
           "INNER JOIN (" +
           "WITH RECURSIVE location_tree AS (" +
           "SELECT id FROM locations WHERE id = :rootLocationId " +
           "UNION ALL " +
           "SELECT l.id FROM locations l " +
           "INNER JOIN location_tree lt ON l.parentId = lt.id " +
           ") SELECT * FROM location_tree" +
           ") lt ON i.locationId = lt.id " +
           "ORDER BY i.name ASC")
    LiveData<List<Item>> getItemsInLocationTree(long rootLocationId);

    class ItemWithLocation {
        public long id;
        public String name;
        public String description;
        public String photoPath;
        public int quantity;
        public long locationId;
        public String locationName;
    }
}

