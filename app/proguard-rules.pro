# Quy tac R8 cho Easy Daily Yoga.
#
# Cac thu vien dang dung (Compose, kotlinx.serialization, DataStore, AdMob, UMP)
# deu tu dong kem quy tac rieng qua consumer rules, nen o day chi giu phan
# dac thu cua app.

# Giu ten lop/ham trong stack trace de doc bao cao su co tren Play Console.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Lop du lieu duoc kotlinx.serialization sinh serializer; plugin da them quy tac,
# dong nay chi de ro rang y dinh.
-keep,includedescriptorclasses class com.coolbean.dailypractice.data.Pose { *; }

# Room tim lop *_Impl bang Class.forName nen R8 khong thay tham chieu va xoa mat.
# App khong dung Room truc tiep, nhung AdMob keo theo WorkManager (dung Room) —
# thieu dong nay thi ban release crash ngay khi khoi dong:
# "Failed to create an instance of androidx.work.impl.WorkDatabase".
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
