package com.coldcase.app;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class CaseRecord {

    @Embedded
    public Case caseItem;

    @Relation(parentColumn = "id", entityColumn = "caseId")
    public List<Evidence> evidenceList;

    @Relation(parentColumn = "id", entityColumn = "caseId")
    public List<Suspect> suspectList;

    @Relation(parentColumn = "id", entityColumn = "caseId")
    public List<Witness> witnessList;

    @Relation(parentColumn = "id", entityColumn = "caseId")
    public List<Report> reportList;

    @Relation(parentColumn = "id", entityColumn = "caseId")
    public List<BoardTask> taskList;

    @Relation(parentColumn = "id", entityColumn = "caseId")
    public List<BoardPhoto> photoList;
}
