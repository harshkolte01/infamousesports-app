package com.infesports.infamousesports.models;

public class Tournament {
    private String tournamentId;
    private String tournamentName;
    private String tournamentBanner;
    private String game;
    private String gameType; // New field for Solo/Squad

    // Registration dates
    private String regStartDate;
    private String regStartTime;
    private String regEndDate;
    private String regEndTime;

    // Match dates
    private String matchStartDate;
    private String matchStartTime;
    private String matchEndDate;
    private String matchEndTime;

    // Entry details
    private boolean isPaidEntry;
    private double entryFee;

    // Tournament details
    private double prizePool;
    private int totalSlots;
    private int teamsPerGroup;
    private int totalGroups;
    private String status;
    private String createdBy;
    private long createdAt;
    private int registeredTeams;

    // Default constructor required for Firebase
    public Tournament() {}

    // Constructor
    public Tournament(String tournamentId, String tournamentName, String tournamentBanner, String game) {
        this.tournamentId = tournamentId;
        this.tournamentName = tournamentName;
        this.tournamentBanner = tournamentBanner;
        this.game = game;
    }

    // Getters and Setters
    public String getTournamentId() { return tournamentId; }
    public void setTournamentId(String tournamentId) { this.tournamentId = tournamentId; }

    public String getTournamentName() { return tournamentName; }
    public void setTournamentName(String tournamentName) { this.tournamentName = tournamentName; }

    public String getTournamentBanner() { return tournamentBanner; }
    public void setTournamentBanner(String tournamentBanner) { this.tournamentBanner = tournamentBanner; }

    public String getGame() { return game; }
    public void setGame(String game) { this.game = game; }

    public String getGameType() { return gameType; }
    public void setGameType(String gameType) { this.gameType = gameType; }

    public String getRegStartDate() { return regStartDate; }
    public void setRegStartDate(String regStartDate) { this.regStartDate = regStartDate; }

    public String getRegStartTime() { return regStartTime; }
    public void setRegStartTime(String regStartTime) { this.regStartTime = regStartTime; }

    public String getRegEndDate() { return regEndDate; }
    public void setRegEndDate(String regEndDate) { this.regEndDate = regEndDate; }

    public String getRegEndTime() { return regEndTime; }
    public void setRegEndTime(String regEndTime) { this.regEndTime = regEndTime; }

    public String getMatchStartDate() { return matchStartDate; }
    public void setMatchStartDate(String matchStartDate) { this.matchStartDate = matchStartDate; }

    public String getMatchStartTime() { return matchStartTime; }
    public void setMatchStartTime(String matchStartTime) { this.matchStartTime = matchStartTime; }

    public String getMatchEndDate() { return matchEndDate; }
    public void setMatchEndDate(String matchEndDate) { this.matchEndDate = matchEndDate; }

    public String getMatchEndTime() { return matchEndTime; }
    public void setMatchEndTime(String matchEndTime) { this.matchEndTime = matchEndTime; }

    public boolean isPaidEntry() { return isPaidEntry; }
    public void setPaidEntry(boolean paidEntry) { isPaidEntry = paidEntry; }

    public double getEntryFee() { return entryFee; }
    public void setEntryFee(double entryFee) { this.entryFee = entryFee; }

    public double getPrizePool() { return prizePool; }
    public void setPrizePool(double prizePool) { this.prizePool = prizePool; }

    public int getTotalSlots() { return totalSlots; }
    public void setTotalSlots(int totalSlots) { this.totalSlots = totalSlots; }

    public int getTeamsPerGroup() { return teamsPerGroup; }
    public void setTeamsPerGroup(int teamsPerGroup) { this.teamsPerGroup = teamsPerGroup; }

    public int getTotalGroups() { return totalGroups; }
    public void setTotalGroups(int totalGroups) { this.totalGroups = totalGroups; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public int getRegisteredTeams() { return registeredTeams; }
    public void setRegisteredTeams(int registeredTeams) { this.registeredTeams = registeredTeams; }
}
