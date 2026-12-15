package com.mtycreate.traintterminal.net;

import java.util.UUID;

/**
 * 一辆列车的交路信息。
 *
 * @param id    列车 UUID
 * @param name  列车名（用于终端/列表展示）
 * @param chain 交路：时刻表里所有车次/标题按顺序用 "/" 连接，如 G1/D23/K1234
 */
public record TrainRoute(UUID id, String name, String chain) {
}
