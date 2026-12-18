package com.sky.mapper;

import com.sky.entity.AddressBook;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface AddressBookMapper {

    @Insert("insert into address_book " +
            "(user_id, consignee, sex, phone, province_code, province_name, city_code, city_name, " +
            "district_code, district_name, detail, label, is_default) " +
            "values " +
            "(#{userId}, #{consignee}, #{sex}, #{phone}, #{provinceCode}, #{provinceName}, #{cityCode}, #{cityName}, " +
            "#{districtCode}, #{districtName}, #{detail}, #{label}, #{isDefault})")
    void insert(AddressBook addressBook);

    List<AddressBook> list(AddressBook addressBook);

    @Select("select * from address_book where id = #{id} and user_id = #{userId}")
    AddressBook getById(AddressBook addressBook);

    int update(AddressBook addressBook);

    @Delete("delete from address_book where id = #{id} and user_id = #{userId}")
    int deleteById(AddressBook addressBook);

    @Update("update address_book set is_default = 0 where user_id = #{userId}")
    void updateIsDefaultByUserId(Long userId);
}