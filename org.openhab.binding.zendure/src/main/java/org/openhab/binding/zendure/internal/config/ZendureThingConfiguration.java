/*
 * OH IBAPL  - OpenHAB bindings for various IB APL drivers, https://github.com/aploese/openhab-ibapl/
 * Copyright (C) 2026, Arne Plöse and individual contributors as indicated
 * by the @authors tag. See the copyright.txt in the distribution for a
 * full listing of individual contributors.
 *
 * This is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as
 * published by the Free Software Foundation; either version 3 of
 * the License, or (at your option) any later version.
 *
 * This software is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this software; if not, write to the Free
 * Software Foundation, Inc., 51 Franklin St, Fifth Floor, Boston, MA
 * 02110-1301 USA, or see the FSF site: http://www.fsf.org.
 */
package org.openhab.binding.zendure.internal.config;

import java.util.Map;
import java.util.TreeMap;

import org.eclipse.jdt.annotation.NonNullByDefault;

/**
 * The class {@link ZendureThingConfiguration} represents the configuration
 * values available for the Solar-Log Binding.
 *
 * @author Arne Plöse - Initial contribution
 */
@NonNullByDefault
public class ZendureThingConfiguration {

    public static final String CONFIG_DEVICE_IP = "deviceIp";
    public static final String CONFIG_SERIAL_NUMBER = "serialNumber";
    public static final String CONFIG_REFRESH_INTERVAL = "refreshInterval";
    public static final String CONFIG_PORT = "port";

    public static final String PARAM_MDNS_ZENDURE = "Zendure";

    public String deviceIp = "";
    public String serialNumber = "";
    public int refreshInterval = 10;
    public int port = 80;
    public String jsonReadPropertyPath = "/properties/report";
    public String jsonWritePropertyPath = "/properties/write";

    public Map<String, Object> getProperties() {
        final Map<String, Object> result = new TreeMap<>();
        result.put(CONFIG_DEVICE_IP, deviceIp);
        result.put(CONFIG_SERIAL_NUMBER, serialNumber);
        result.put(CONFIG_REFRESH_INTERVAL, refreshInterval);
        result.put(CONFIG_PORT, port);
        return result;
    }
}
