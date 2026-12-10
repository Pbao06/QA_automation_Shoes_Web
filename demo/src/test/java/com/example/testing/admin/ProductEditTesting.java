package com.example.testing.admin;
import com.example.testing.*;
import com.example.page.*;
import com.example.page.admin.*;
import com.example.models.admin.*;
import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;
import static org.testng.Assert.*;

@Test(groups = {"admin", "regression"})
public class ProductEditTesting extends BaseTest{

    // Brand scope valid: Atelier,  Nova
    // Cate scope valid : Shoes, Bags, Accessories
    // Status scope valid : Active , Inactive


    @DataProvider(name="DataProductEdit")
    public Object[][] getDataProductEdit()
    {
        String imagePath = TestDataUtil.resolveResourcePath("testdata/Banner_maison.jpeg");
        return new  Object[][] 
        {
          {
                new ProductEditClass(
                    "Test 1",
                    "phan-bao",
                    "Test Description",
                    450,
                    440, // sale price must not exceed regular price 
                    "Black,White",
                    "Nova",
                    "Bags",
                    "Active",
                    imagePath
                )
            }  
        };
    }
    @Test(dataProvider="DataProductEdit")
    public void HappyPath(ProductEditClass data) {
        openUrl("/login");

    // 1. Login -> vào trang danh sách sản phẩm
    ProductsAdminPage listPage = new LoginPage(driver)
            .typeLogin("admin@example.com", "Admin@123")
            .clickAdmin()
            .clickProducts();

    // 2. Mở trang edit theo TÊN CŨ của sản phẩm
    ProductEdit editPage = listPage.clickProductEdit("Structured Chelsea Boot");

    // 3. Sửa dữ liệu + upload ảnh + đặt primary + Save
    ProductsAdminPage listAfterSave = editPage.EditProduct(data);

    // 4. Kiểm tra trang danh sách: tìm hàng theo TÊN MỚI rồi so slug, brand, category, price, sale price
    boolean edited = listAfterSave.isEditSuccess(data);

    assertTrue(edited, "Test case fail - Edit Product validation failed");
    }
}