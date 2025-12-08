package com.beihang.zhouyi.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.beihang.zhouyi.model.util.AssetUtils;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

/**
 * 数据库帮助类（匹配PRD“离线可用”“历史记录”要求）
 */
public class DivinationDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "zhouyi_divination.db";
    private static final int DB_VERSION = 1;
    private Context mContext;

    // 表名
    public static final String TABLE_BAZI_HISTORY = "bazi_history"; // 八字历史
    public static final String TABLE_TAROT_HISTORY = "tarot_history"; // 塔罗历史
    public static final String TABLE_OFFLINE_DATA = "offline_data"; // 离线解读库

    // 八字历史表SQL
    private static final String CREATE_BAZI_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_BAZI_HISTORY + " (" +
            "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "birth_info TEXT NOT NULL, " + // 出生信息（JSON）
            "bazi_result TEXT NOT NULL, " + // 排盘结果（JSON）
            "create_time LONG NOT NULL)"; // 生成时间

    // 离线解读库表SQL
    private static final String CREATE_OFFLINE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_OFFLINE_DATA + " (" +
            "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "data_type TEXT NOT NULL, " + // 类型（bazi/ziwei/tarot）
            "key_word TEXT NOT NULL, " + // 关键字（如“甲木”“魔术师”）
            "content TEXT NOT NULL)"; // 解读内容

    public DivinationDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.mContext = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_BAZI_TABLE);
        db.execSQL(CREATE_OFFLINE_TABLE);
        // 初始化离线数据（从assets加载到SQLite）
        initOfflineData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 版本升级逻辑
    }

    /**
     * 初始化离线解读库（PRD“离线可用”核心）
     */
    private void initOfflineData(SQLiteDatabase db) {
        try {
            // 1. 加载八字解读库（assets/bazi/bazi_interpret.json）
            String baziJson = AssetUtils.readAssetFile(mContext, "bazi/bazi_interpret.json");
            JSONArray baziArray = JSONArray.parseArray(baziJson);

            // 2. 批量插入数据库
            db.beginTransaction();
            for (int i = 0; i < baziArray.size(); i++) {
                JSONObject item = baziArray.getJSONObject(i);
                String sql = String.format(
                        "INSERT INTO %s (data_type, key_word, content) VALUES ('bazi', '%s', '%s')",
                        TABLE_OFFLINE_DATA,
                        item.getString("key"),
                        item.getString("content")
                );
                db.execSQL(sql);
            }
            db.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
        }
    }
}