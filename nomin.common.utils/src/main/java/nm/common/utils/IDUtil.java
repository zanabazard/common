/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package nm.common.utils;

import java.util.concurrent.atomic.AtomicLong;

/**
 *
 * @author toog
 */
public class IDUtil {

    public static final long MILLIS_2022_09_22 = 1663838023584L;
    public static final long svrBits = 5L;
    public static final long seqBits = 10L;

    private static final long svrMax = (long) Math.pow(2L, svrBits); // 2L ^ svrBits;
    private static final long seqMax = (long) Math.pow(2L, seqBits); // 2L ^ seqBits;

    // seqMax нь нэг миллисекундэд гарч болох id-ны тоо,
    // тэгвэл нэг id-г гаргахдаа, доод тал нь 1ms / seqMax наносекунд ажиллах
    // хэрэгтэй
    private static final long elapsedNano = 1_000_000L / seqMax;

    private static long serverId = 0L;
    private static final AtomicLong SEQ = new AtomicLong(0L);

    public IDUtil() {
    }

    public static void assignServer(long _serverId) {
        if (_serverId > 0L && serverId == 0L) {
            serverId = _serverId % svrMax;
        }
    }

    public static synchronized long next() {
        long t0 = System.nanoTime();
        long id = System.currentTimeMillis();

        id = id - MILLIS_2022_09_22;

        id = id << svrBits;
        id |= serverId;

        id = id << seqBits;
        id |= SEQ.incrementAndGet() % seqMax;

        // elapsedNano орчим унтчих, тэгвэл id нь давхцахгүй
        while (System.nanoTime() < t0 + elapsedNano) {
        }
        return id;
    }

    public static long extractServerId(long id) {
        long s = id >> seqBits;
        long svr = s & ((1 << svrBits) - 1);
        return svr;
    }

    public static java.sql.Timestamp extractTimestamp(long id) {
        long s = id >> (seqBits + svrBits);
        return new java.sql.Timestamp(s + MILLIS_2022_09_22);
    }
}
