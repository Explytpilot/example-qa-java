package com.explyt.demo.api.model;

import java.util.List;

/**
 * DTO для POST /addNewTeam (согласно api-docs.json и addNewTeam.md)
 */
public class TeamModel {
    public String teamname;          // @NotNull + pattern ^[a-zA-z 0-9]*$
    public String teammail;          // @Email (optional)
    public String teamphone;         // @NotNull + pattern ("(^$|[+]{0,1}[0-9]*)")
    public String contactperson;     // @NotNull + pattern ^[A-Za-zÀ-ÖØ-öø-ÿ' ]*$

    // дополнительные поля по спецификации (опциональны)
    public Integer tenantId;
    public Integer teamId;
    public String app;
    public Boolean showDeleteTeam;
    public String tenantName;
    public List<String> envList;     // сохраняется как CSV на сервере

    public TeamModel() {}

    public TeamModel(String teamname, String contactperson, String teamphone) {
        this.teamname = teamname;
        this.contactperson = contactperson;
        this.teamphone = teamphone;
    }

    public TeamModel withMail(String mail) { this.teammail = mail; return this; }
    public TeamModel withEnvList(List<String> envs) { this.envList = envs; return this; }
    public TeamModel withTenantId(Integer tenantId) { this.tenantId = tenantId; return this; }
    public TeamModel withTeamId(Integer teamId) { this.teamId = teamId; return this; }
    public TeamModel withApp(String app) { this.app = app; return this; }
    public TeamModel withShowDelete(Boolean show) { this.showDeleteTeam = show; return this; }
    public TeamModel withTenantName(String name) { this.tenantName = name; return this; }
}
