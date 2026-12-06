
package com.coldcase.app;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(
        entities = {
                Case.class,
                BoardTask.class,
                BoardPhoto.class,
                Evidence.class,
                Suspect.class,
                Witness.class,
                User.class,
                Report.class
        },
        version = 9,
        exportSchema = false
)
public abstract class CaseDatabase extends RoomDatabase {

    private static volatile CaseDatabase INSTANCE;

    public abstract CaseDao caseDao();
    public abstract BoardTaskDao boardTaskDao();
    public abstract BoardPhotoDao boardPhotoDao();
    public abstract EvidenceDao evidenceDao();
    public abstract SuspectDao suspectDao();
    public abstract WitnessDao witnessDao();
    public abstract UserDao userDao();
    public abstract ReportDao reportDao();

    private static final Migration MIGRATION_1_2 =
            new Migration(1, 2) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `board_tasks` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`caseId` INTEGER NOT NULL, " +
                                    "`title` TEXT, " +
                                    "`description` TEXT, " +
                                    "`status` TEXT, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    private static final Migration MIGRATION_2_3 =
            new Migration(2, 3) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {

                    database.execSQL(
                            "ALTER TABLE `board_tasks` ADD COLUMN `priority` TEXT"
                    );

                    database.execSQL(
                            "ALTER TABLE `board_tasks` ADD COLUMN `photoUri` TEXT"
                    );

                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `board_photos` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`caseId` INTEGER NOT NULL, " +
                                    "`imageUri` TEXT, " +
                                    "`caption` TEXT, " +
                                    "`positionX` REAL NOT NULL, " +
                                    "`positionY` REAL NOT NULL, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    private static final Migration MIGRATION_3_4 =
            new Migration(3, 4) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {

                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `evidence` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`caseId` INTEGER NOT NULL, " +
                                    "`title` TEXT, " +
                                    "`category` TEXT, " +
                                    "`description` TEXT, " +
                                    "`locationFound` TEXT, " +
                                    "`imageUri` TEXT, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    private static final Migration MIGRATION_4_5 =
            new Migration(4, 5) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "ALTER TABLE `board_tasks` ADD COLUMN `positionX` REAL NOT NULL DEFAULT 0"
                    );
                    database.execSQL(
                            "ALTER TABLE `board_tasks` ADD COLUMN `positionY` REAL NOT NULL DEFAULT 0"
                    );
                }
            };

    private static final Migration MIGRATION_5_6 =
            new Migration(5, 6) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `suspects` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`caseId` INTEGER NOT NULL, " +
                                    "`name` TEXT, " +
                                    "`age` INTEGER NOT NULL, " +
                                    "`description` TEXT, " +
                                    "`status` TEXT, " +
                                    "`imageUri` TEXT, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    private static final Migration MIGRATION_6_7 =
            new Migration(6, 7) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `witnesses` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`caseId` INTEGER NOT NULL, " +
                                    "`name` TEXT, " +
                                    "`age` INTEGER NOT NULL, " +
                                    "`contact` TEXT, " +
                                    "`statement` TEXT, " +
                                    "`reliability` TEXT, " +
                                    "`interviewDate` TEXT, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    private static final Migration MIGRATION_7_8 =
            new Migration(7, 8) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`fullName` TEXT, " +
                                    "`matricule` TEXT, " +
                                    "`password` TEXT, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    private static final Migration MIGRATION_8_9 =
            new Migration(8, 9) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `reports` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`caseId` INTEGER NOT NULL, " +
                                    "`title` TEXT, " +
                                    "`investigator` TEXT, " +
                                    "`reportType` TEXT, " +
                                    "`date` TEXT, " +
                                    "`content` TEXT, " +
                                    "`status` TEXT, " +
                                    "`createdAt` INTEGER NOT NULL)"
                    );
                }
            };

    public static CaseDatabase getDatabase(Context context) {

        if (INSTANCE == null) {
            synchronized (CaseDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    CaseDatabase.class,
                                    "coldcase_database"
                            )
                            .addMigrations(
                                    MIGRATION_1_2,
                                    MIGRATION_2_3,
                                    MIGRATION_3_4,
                                    MIGRATION_4_5,
                                    MIGRATION_5_6,
                                    MIGRATION_6_7,
                                    MIGRATION_7_8,
                                    MIGRATION_8_9
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }

        return INSTANCE;
    }
}
