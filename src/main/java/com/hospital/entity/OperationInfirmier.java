package com.hospital.entity;
import jakarta.persistence.*;
@Entity @Table(name="operation_infirmier") @IdClass(OperationInfirmierId.class)
public class OperationInfirmier {
 @Id @ManyToOne(optional=false) @JoinColumn(name="id_operation") private Operation operation;
 @Id @ManyToOne(optional=false) @JoinColumn(name="id_infirmier") private Infirmier infirmier;
 @Column(name="role_dans_operation",length=100) private String roleDansOperation;
 public OperationInfirmier(){} public Operation getOperation(){return operation;} public void setOperation(Operation v){operation=v;} public Infirmier getInfirmier(){return infirmier;} public void setInfirmier(Infirmier v){infirmier=v;} public String getRoleDansOperation(){return roleDansOperation;} public void setRoleDansOperation(String v){roleDansOperation=v;}
}
