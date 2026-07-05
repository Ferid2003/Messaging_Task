package farid.aghazada.service2.Entity;

import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "workload")
public class WorkloadEntity {

    @Id
    private String trainerUsername;

    @NotBlank(message = "Trainer first name cannot be blank")
    @Column(nullable = false)
    private String trainerFirstName;

    @NotBlank(message = "Trainer last name cannot be blank")
    @Column(nullable = false)
    private String trainerLastName;

    @NotNull(message = "isActive cannot be null")
    @Column(nullable = false)
    private Boolean isActive;

    @Convert(converter = WorkloadMapConverter.class)
    @Column(columnDefinition = "TEXT")
    private Map<Integer, Map<Integer, Long>> trainerWorkload;

    public String getTrainerUsername() {
        return trainerUsername;
    }

    public void setTrainerUsername(String trainerUsername) {
        this.trainerUsername = trainerUsername;
    }

    public String getTrainerFirstName() {
        return trainerFirstName;
    }

    public void setTrainerFirstName(String trainerFirstName) {
        this.trainerFirstName = trainerFirstName;
    }

    public String getTrainerLastName() {
        return trainerLastName;
    }

    public void setTrainerLastName(String trainerLastName) {
        this.trainerLastName = trainerLastName;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Map<Integer, Map<Integer, Long>> getTrainerWorkload() {
        return trainerWorkload;
    }

    public void setTrainerWorkload(Map<Integer, Map<Integer, Long>> trainerWorkload) {
        this.trainerWorkload = trainerWorkload;
    }

}
