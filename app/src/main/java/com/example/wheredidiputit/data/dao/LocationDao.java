package com.example.wheredidiputit.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.wheredidiputit.data.entity.Location;

import java.util.List;


@Dao
public interface LocationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Location location);
    
    @Update
    void update(Location location);
    
    @Delete
    void delete(Location location);
    
    @Query("DELETE FROM locations WHERE id = :locationId")
    void deleteById(long locationId);

    @Query("SELECT * FROM locations WHERE id = :locationId")
    LiveData<Location> getLocationById(long locationId);
    
    @Query("SELECT * FROM locations WHERE id = :locationId")
    Location getLocationByIdSync(long locationId);
    

    @Query("SELECT * FROM locations ORDER BY name ASC")
    LiveData<List<Location>> getAllLocations();

    @Query("SELECT * FROM locations WHERE parentId IS NULL ORDER BY name ASC LIMIT 1")
    LiveData<Location> getRootLocation();
    
    // Получение дочерних мест
    @Query("SELECT * FROM locations WHERE parentId = :parentId ORDER BY name ASC")
    LiveData<List<Location>> getChildLocations(long parentId);


    // Поиск мест по названию
    @Query("SELECT * FROM locations WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    LiveData<List<Location>> searchLocationsByName(String query);

    // Подсчет всех мест
    @Query("SELECT COUNT(*) FROM locations")
    int countLocations();

    // Получение полного пути к месту (для breadcrumbs)
    @Query("WITH RECURSIVE location_path AS (" +
           "SELECT id, name, parentId, 0 as level " +
           "FROM locations WHERE id = :locationId " +
           "UNION ALL " +
           "SELECT l.id, l.name, l.parentId, lp.level + 1 " +
           "FROM locations l " +
           "INNER JOIN location_path lp ON l.id = lp.parentId " +
           ") " +
           "SELECT * FROM location_path ORDER BY level DESC")
    List<Location> getLocationPath(long locationId);


    // Проверка существования места
    @Query("SELECT COUNT(*) FROM locations WHERE id = :locationId")
    int locationExists(long locationId);

    // Подсчет количества дочерних мест
    @Query("SELECT COUNT(*) FROM locations WHERE parentId = :parentId")
    int getChildLocationsCount(long parentId);
    
    // Подсчет количества вещей в месте
    @Query("SELECT COUNT(*) FROM items WHERE locationId = :locationId")
    int getItemsCount(long locationId);
    
    // Получение всех мест в иерархии (включая поддерево)
    @Query("WITH RECURSIVE location_tree AS (" +
           "SELECT id, name, parentId, 0 as level " +
           "FROM locations WHERE id = :rootLocationId " +
           "UNION ALL " +
           "SELECT l.id, l.name, l.parentId, lt.level + 1 " +
           "FROM locations l " +
           "INNER JOIN location_tree lt ON l.parentId = lt.id " +
           ") " +
           "SELECT * FROM location_tree ORDER BY level, name")
    List<Location> getLocationTree(long rootLocationId);

    @Query("WITH RECURSIVE location_tree AS (" +
            "SELECT id, name, parentId FROM locations WHERE id = :rootId " +
            "UNION ALL " +
            "SELECT l.id, l.name, l.parentId FROM locations l " +
            "INNER JOIN location_tree lt ON l.parentId = lt.id" +
            ") SELECT * FROM location_tree")
    List<Location> getLocationTreeSync(long rootId);

    @Query("WITH RECURSIVE location_tree(id, name, parentId, description, photoPath) AS (" +
            "SELECT id, name, parentId, description, photoPath FROM locations WHERE id = :rootId " +
            "UNION ALL " +
            "SELECT l.id, l.name, l.parentId, l.description, l.photoPath " +
            "FROM locations l JOIN location_tree lt ON l.parentId = lt.id" +
            ") SELECT * FROM location_tree")
    LiveData<List<Location>> getLocationTreeLiveData(long rootId);
}

