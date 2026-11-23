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
module org.openhab.binding.zendure {
    requires java.logging;

    requires javax.jmdns;

    requires org.slf4j;
    
    requires org.eclipse.jdt.annotation;
    
    requires com.google.gson;

    requires osgi.core;

    requires org.osgi.service.component;
    requires org.osgi.service.component.annotations;
    requires org.osgi.service.cm;

    requires org.openhab.core;
    requires org.openhab.core.config.core;
    requires org.openhab.core.config.discovery;
    requires org.openhab.core.config.discovery.mdns;

    requires org.openhab.core.io.console;
    requires org.openhab.core.io.net;
    
    
    requires org.openhab.core.thing;

}
