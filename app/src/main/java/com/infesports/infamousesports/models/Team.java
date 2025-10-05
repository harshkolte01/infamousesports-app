package com.infesports.infamousesports.models;

public class Team {
    private String teamId;
    private String teamName;
    private String teamCode;
    private String game;
    private String teamLeaderId;
    private String teamLeaderName;
    private String player1Id;
    private String player1Name;
    private String player2Id;
    private String player2Name;
    private String player3Id;
    private String player3Name;
    private String player4Id;
    private String player4Name;
    private String teamLogoUrl;
    private long createdAt;

    public Team() {
        // Default constructor required for Firebase
    }

    public Team(String teamId, String teamName, String teamCode, String game,
                String teamLeaderId, String teamLeaderName, String teamLogoUrl, long createdAt) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.teamCode = teamCode;
        this.game = game;
        this.teamLeaderId = teamLeaderId;
        this.teamLeaderName = teamLeaderName;
        this.player1Id = teamLeaderId;
        this.player1Name = teamLeaderName;
        this.player2Id = "";
        this.player2Name = "Not Set";
        this.player3Id = "";
        this.player3Name = "Not Set";
        this.player4Id = "";
        this.player4Name = "Not Set";
        this.teamLogoUrl = teamLogoUrl;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getTeamId() { return teamId; }
    public void setTeamId(String teamId) { this.teamId = teamId; }

    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }

    public String getTeamCode() { return teamCode; }
    public void setTeamCode(String teamCode) { this.teamCode = teamCode; }

    public String getGame() { return game; }
    public void setGame(String game) { this.game = game; }

    public String getTeamLeaderId() { return teamLeaderId; }
    public void setTeamLeaderId(String teamLeaderId) { this.teamLeaderId = teamLeaderId; }

    public String getTeamLeaderName() { return teamLeaderName; }
    public void setTeamLeaderName(String teamLeaderName) { this.teamLeaderName = teamLeaderName; }

    public String getPlayer1Id() { return player1Id; }
    public void setPlayer1Id(String player1Id) { this.player1Id = player1Id; }

    public String getPlayer1Name() { return player1Name; }
    public void setPlayer1Name(String player1Name) { this.player1Name = player1Name; }

    public String getPlayer2Id() { return player2Id; }
    public void setPlayer2Id(String player2Id) { this.player2Id = player2Id; }

    public String getPlayer2Name() { return player2Name; }
    public void setPlayer2Name(String player2Name) { this.player2Name = player2Name; }

    public String getPlayer3Id() { return player3Id; }
    public void setPlayer3Id(String player3Id) { this.player3Id = player3Id; }

    public String getPlayer3Name() { return player3Name; }
    public void setPlayer3Name(String player3Name) { this.player3Name = player3Name; }

    public String getPlayer4Id() { return player4Id; }
    public void setPlayer4Id(String player4Id) { this.player4Id = player4Id; }

    public String getPlayer4Name() { return player4Name; }
    public void setPlayer4Name(String player4Name) { this.player4Name = player4Name; }

    public String getTeamLogoUrl() { return teamLogoUrl; }
    public void setTeamLogoUrl(String teamLogoUrl) { this.teamLogoUrl = teamLogoUrl; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}

