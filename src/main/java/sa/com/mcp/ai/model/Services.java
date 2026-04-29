package sa.com.mcp.ai.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "services")
@Schema(description = "A service that a beneficiary is enrolled in.")
public class Services {

    @Id
    @Schema(description = "Unique service record identifier.", example = "1")
    private String id;

    @Schema(description = "The user identifier this service is assigned to.", example = "u100")
    private String userId;

    @Schema(description = "English name of the service.", example = "Disabled Parking Card")
    private String nameEn;

    @Schema(description = "Arabic name of the service.", example = "بطاقة صف السيارة")
    private String nameAr;

    protected Services() {
    }

    public Services(String id, String userId, String nameEn, String nameAr) {
        this.id = id;
        this.userId = userId;
        this.nameEn = nameEn;
        this.nameAr = nameAr;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getNameEn() {
        return nameEn;
    }

    public String getNameAr() {
        return nameAr;
    }
}
