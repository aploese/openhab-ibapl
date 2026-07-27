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
package de.ibapl.openhab.binding.zendure.internal.discovery;

import de.ibapl.openhab.binding.zendure.internal.ZendureBindingConstants;
import de.ibapl.openhab.binding.zendure.internal.ZendureBindingConstants.ThingType;
import de.ibapl.openhab.binding.zendure.internal.config.ZendureThingConfiguration;
import java.net.Inet4Address;
import java.util.Enumeration;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.jmdns.ServiceInfo;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.openhab.core.config.discovery.DiscoveryResult;
import org.openhab.core.config.discovery.DiscoveryResultBuilder;
import org.openhab.core.config.discovery.mdns.MDNSDiscoveryParticipant;
import org.openhab.core.thing.ThingTypeUID;
import org.openhab.core.thing.ThingUID;
import org.osgi.service.component.ComponentContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;

/**
 * This class identifies Shelly devices by their mDNS service information.
 *
 * @author Markus Michels - Initial contribution
 */
@NonNullByDefault
@Component(service = MDNSDiscoveryParticipant.class)
public class ZendureMDNSDiscoveryParticipant implements MDNSDiscoveryParticipant {

    public static final String SERVICE_TYPE = "_http._tcp.local.";

    private final static Logger LOG = Logger.getLogger(ZendureMDNSDiscoveryParticipant.class.getCanonicalName());

    @Activate
    public ZendureMDNSDiscoveryParticipant() {
        LOG.fine("Activating Zendure mDNS discovery service");
    }

    @Override
    public Set<ThingTypeUID> getSupportedThingTypeUIDs() {
        return ZendureBindingConstants.SUPPORTED_THING_TYPES;
    }

    @Override
    public String getServiceType() {
        return SERVICE_TYPE;
    }

    /**
     * Process updates to Binding Config
     *
     * @param componentContext
     */
    @Modified
    protected void modified(final ComponentContext componentContext) {
        LOG.severe("TODO Zendure Binding Configuration modified - not implemented");
    }

    @Override
    public @Nullable
    DiscoveryResult createResult(final ServiceInfo service) {
        final String serviceName = service.getName();
        final String[] splitted = serviceName.split("-");
        if (splitted.length != 3) {
            LOG.log(Level.SEVERE, "Discovered Device: {0} only 2 - are allowed in name .", new Object[]{serviceName});
            return null;
        } else {
            if (!"Zendure".equals(splitted[0])) {
                LOG.log(Level.SEVERE, "Discovered Device: {0} first part must be \"Zendure\".", new Object[]{serviceName});
                return null;
            }
        }
        final String deviceName = splitted[1];
        final String serialNumber = splitted[2];

        final Inet4Address[] inet4Addresses = service.getInet4Addresses();
        if (inet4Addresses.length == 0) {
            LOG.log(Level.SEVERE, "Discovered Device: {0} has no IP address dropping for now.", new Object[]{serviceName});
            return null;
        }

        ZendureThingConfiguration config = new ZendureThingConfiguration();
        config.deviceIp = inet4Addresses[0].getHostAddress();
        config.serialNumber = serialNumber;
        config.port = service.getPort();

        final String label;
        switch (deviceName) {
            case "solarFlow800" -> {
                label = "SolarFlow 800";
            }
            case "solarFlow800Pro" -> {
                label = "SolarFlow 800 Pro";
            }
            case "solarFlow1600AC+" -> {
                label = "SolarFlow 1600 AC+";
            }
            default -> {
                LOG.log(Level.SEVERE, "Device: {0} unknown Thing type: {1}", new Object[]{serviceName, deviceName});
                return null;
            }
        }

        Map<String, Object> properties = config.getProperties();

        Enumeration<String> value = service.getPropertyNames();
        while (value.hasMoreElements()) {
            final String name = value.nextElement();
            properties.put(name, service.getPropertyString(name));
        }

        return DiscoveryResultBuilder.create(getThingUID(service)).
                withProperties(properties).
                withLabel(label).
                withRepresentationProperty("serialNumber").
                build();
    }

    @Override
    public @Nullable
    ThingUID getThingUID(ServiceInfo service) {
        String serviceName = service.getName();
        if (serviceName == null) {
            LOG.log(Level.SEVERE, "serviceName is null");
            return null;
        }
        String[] splitted = serviceName.split("-");
        if (splitted.length != 3) {
            LOG.log(Level.SEVERE, "Discovered Device: {0} only 2 - are allowed in name .", new Object[]{serviceName});
            return null;
        } else {
            if (!"Zendure".equals(splitted[0])) {
                LOG.log(Level.SEVERE, "Discovered Device: {0} first part must be \"Zendure\".", new Object[]{serviceName});
                return null;
            }
        }
        String deviceName = splitted[1];
        String serialNumber = splitted[2];

        ThingType thingType;
        switch (deviceName) {
            case "solarFlow800" -> {
                thingType = ThingType.SOLAR_FLOW_800;
            }
            case "solarFlow800Pro" -> {
                thingType = ThingType.SOLAR_FLOW_800_PRO;
            }
            case "solarFlow1600AC+" -> {
                thingType = ThingType.SOLAR_FLOW_1600AC_PLUS;
            }
            default -> {
                LOG.log(Level.SEVERE, "Device: {0} unknown Thing type: {1}", new Object[]{serviceName, deviceName});
                return null;
            }
        }
        return new ThingUID(thingType.thingTypeUID, serialNumber);
    }
}
