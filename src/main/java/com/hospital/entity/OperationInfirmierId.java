package com.hospital.entity;
import java.io.Serializable; import java.util.Objects;
public class OperationInfirmierId implements Serializable { public Long operation; public Long infirmier; public OperationInfirmierId(){} public OperationInfirmierId(Long o,Long i){operation=o;infirmier=i;} public boolean equals(Object x){if(this==x)return true;if(!(x instanceof OperationInfirmierId k))return false;return Objects.equals(operation,k.operation)&&Objects.equals(infirmier,k.infirmier);} public int hashCode(){return Objects.hash(operation,infirmier);} }
