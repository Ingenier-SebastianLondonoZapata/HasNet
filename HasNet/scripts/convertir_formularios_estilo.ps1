param(
    [Parameter(Mandatory = $true)][string[]]$Formularios,
    [string[]]$Propiedades = @()
)

$ErrorActionPreference = 'Stop'

$PAQUETE = 'Vista.Estilos.Componentes'
$TIPOS = @{
    'javax.swing.JButton'    = @{ Clase = 'BotonAccion'; Quitar = @('background', 'foreground', 'font', 'border', 'margin', 'horizontalTextPosition', 'cursor', 'iconTextGap', 'contentAreaFilled', 'focusPainted', 'borderPainted') }
    'javax.swing.JTextField' = @{ Clase = 'CampoTexto'; Quitar = @('background', 'border', 'cursor') }
    'javax.swing.JLabel'     = @{ Clase = 'Etiqueta'; Quitar = @('cursor') }
    'javax.swing.JComboBox'  = @{ Clase = 'CampoLista'; Quitar = @('background', 'cursor') }
    'javax.swing.JTable'     = @{ Clase = 'TablaEstilo'; Quitar = @('cursor') }
}
$FONDO_PANTALLA = @{ r = 'fb'; g = 'fc'; b = 'fd'; java = '251, 252, 253' }
$FONDO_TARJETA = @{ r = 'ff'; g = 'ff'; b = 'ff'; java = '255, 255, 255' }
$BORDE = @{ r = 'dd'; g = 'e2'; b = 'e8'; java = '221, 226, 232' }

function Get-Propiedad($nodo, $nombre) {
    $props = $nodo.SelectSingleNode('Properties')
    if ($null -eq $props) { return $null }
    foreach ($p in $props.SelectNodes('Property')) { if ($p.GetAttribute('name') -eq $nombre) { return $p } }
    return $null
}

function Remove-Propiedad($nodo, $nombre) {
    $p = Get-Propiedad $nodo $nombre
    if ($null -eq $p) { return $false }
    $anterior = $p.PreviousSibling
    if ($null -ne $anterior -and $anterior.NodeType -eq [System.Xml.XmlNodeType]::Whitespace) {
        [void]$p.ParentNode.RemoveChild($anterior)
    }
    [void]$p.ParentNode.RemoveChild($p)
    return $true
}

function Add-ConSangria($doc, $padre, $elemento, [bool]$alInicio) {
    $referencia = $null
    foreach ($hijo in $padre.ChildNodes) {
        if ($hijo.NodeType -eq [System.Xml.XmlNodeType]::Element) { $referencia = $hijo; if ($alInicio) { break } }
    }
    $sangria = "`n"
    if ($null -ne $referencia -and $null -ne $referencia.PreviousSibling -and $referencia.PreviousSibling.NodeType -eq [System.Xml.XmlNodeType]::Whitespace) {
        $sangria = $referencia.PreviousSibling.Value
    }
    $espacio = $doc.CreateWhitespace($sangria)
    if ($null -eq $referencia) {
        foreach ($hijo in @($padre.ChildNodes)) { [void]$padre.RemoveChild($hijo) }
        $base = "`n"
        if ($null -ne $padre.PreviousSibling -and $padre.PreviousSibling.NodeType -eq [System.Xml.XmlNodeType]::Whitespace) {
            $base = $padre.PreviousSibling.Value
        }
        [void]$padre.AppendChild($doc.CreateWhitespace($base + '  '))
        [void]$padre.AppendChild($elemento)
        [void]$padre.AppendChild($doc.CreateWhitespace($base))
    } elseif ($alInicio) {
        [void]$padre.InsertBefore($elemento, $referencia)
        [void]$padre.InsertBefore($espacio, $referencia)
    } else {
        [void]$padre.InsertAfter($elemento, $referencia)
        [void]$padre.InsertAfter($espacio, $referencia)
    }
}

function Get-NodoPropiedades($doc, $nodo) {
    $props = $nodo.SelectSingleNode('Properties')
    if ($null -eq $props) {
        $props = $doc.CreateElement('Properties')
        Add-ConSangria $doc $nodo $props $true
    }
    return $props
}

function Set-PropiedadSimple($doc, $nodo, $nombre, $tipo, $valor) {
    $props = Get-NodoPropiedades $doc $nodo
    [void](Remove-Propiedad $nodo $nombre)
    $p = $doc.CreateElement('Property')
    $p.SetAttribute('name', $nombre)
    $p.SetAttribute('type', $tipo)
    $p.SetAttribute('value', $valor)
    Add-ConSangria $doc $props $p $false
}

function Set-Fondo($doc, $nodo, $color) {
    Set-ColorPropiedad $doc $nodo 'background' $color
}

function Set-ColorPropiedad($doc, $nodo, $nombre, $color) {
    [void](Remove-Propiedad $nodo $nombre)
    $props = Get-NodoPropiedades $doc $nodo
    $p = $doc.CreateElement('Property')
    $p.SetAttribute('name', $nombre)
    $p.SetAttribute('type', 'java.awt.Color')
    $p.SetAttribute('editor', 'org.netbeans.beaninfo.editors.ColorEditor')
    $c = $doc.CreateElement('Color')
    $c.SetAttribute('blue', $color.b)
    $c.SetAttribute('green', $color.g)
    $c.SetAttribute('red', $color.r)
    $c.SetAttribute('type', 'rgb')
    [void]$p.AppendChild($c)
    Add-ConSangria $doc $props $p $true
}

function Test-CreacionPersonalizada($nodo) {
    foreach ($aux in $nodo.SelectNodes('AuxValues/AuxValue')) {
        if ($aux.GetAttribute('name') -like 'JavaCodeGenerator_CreateCodeCustom*') { return $true }
    }
    return $false
}

function Test-ColorOscuro($propiedad) {
    $c = $propiedad.SelectSingleNode('Color')
    if ($null -eq $c -or $c.GetAttribute('type') -ne 'rgb') { return $false }
    $valores = @([Convert]::ToInt32($c.GetAttribute('red'), 16), [Convert]::ToInt32($c.GetAttribute('green'), 16), [Convert]::ToInt32($c.GetAttribute('blue'), 16))
    $max = ($valores | Measure-Object -Maximum).Maximum
    $min = ($valores | Measure-Object -Minimum).Minimum
    return ($max -lt 90 -and ($max - $min) -lt 25)
}

function Get-TituloBorde($nodo) {
    $borde = Get-Propiedad $nodo 'border'
    if ($null -eq $borde) { return $null }
    $info = $borde.SelectSingleNode('Border')
    if ($null -eq $info) { return '' }
    $clase = $info.GetAttribute('info')
    if ($clase -like '*EmptyBorderInfo') { return $null }
    $titulado = $info.SelectSingleNode('TitledBorder')
    if ($null -ne $titulado) { return $titulado.GetAttribute('title') }
    return ''
}

function Test-HijoDePestanas($nodo) {
    $contenedor = $nodo.ParentNode.ParentNode
    if ($null -eq $contenedor -or $contenedor.NodeType -ne [System.Xml.XmlNodeType]::Element) { return $false }
    $layout = $contenedor.SelectSingleNode('Layout')
    return ($null -ne $layout -and $layout.GetAttribute('class') -like '*JTabbedPaneSupportLayout')
}

function Test-DentroDeTarjeta($nodo) {
    $actual = $nodo.ParentNode
    while ($null -ne $actual -and $actual.NodeType -eq [System.Xml.XmlNodeType]::Element) {
        if ($actual.LocalName -eq 'Container') {
            if ($actual.GetAttribute('class') -eq "$PAQUETE.PanelTarjeta" -or (Test-HijoDePestanas $actual)) { return $true }
        }
        $actual = $actual.ParentNode
    }
    return $false
}

function ConvertTo-NombreSetter($propiedad) {
    return 'set' + $propiedad.Substring(0, 1).ToUpper() + $propiedad.Substring(1)
}

foreach ($rutaForm in $Formularios) {
    $rutaForm = (Resolve-Path $rutaForm).Path
    $rutaJava = [IO.Path]::ChangeExtension($rutaForm, '.java')
    if (-not (Test-Path -LiteralPath $rutaJava)) {
        Write-Warning "$rutaForm no tiene archivo .java; se omite"
        continue
    }
    $doc = New-Object System.Xml.XmlDocument
    $doc.PreserveWhitespace = $true
    $doc.Load($rutaForm)
    $java = [IO.File]::ReadAllText($rutaJava)

    $cambios = New-Object System.Collections.ArrayList

    foreach ($nodo in @($doc.SelectNodes('//Component | //Container'))) {
        $clase = $nodo.GetAttribute('class')
        $nombre = $nodo.GetAttribute('name')
        if ([string]::IsNullOrEmpty($nombre) -or (Test-CreacionPersonalizada $nodo)) { continue }

        if ($clase -eq 'javax.swing.JPanel') {
            $titulo = Get-TituloBorde $nodo
            if ($null -ne $titulo) {
                $nodo.SetAttribute('class', "$PAQUETE.PanelTarjeta")
                [void](Remove-Propiedad $nodo 'background')
                [void](Remove-Propiedad $nodo 'border')
                if ($titulo -ne '') { Set-PropiedadSimple $doc $nodo 'titulo' 'java.lang.String' $titulo }
                [void]$cambios.Add(@{ Nombre = $nombre; Original = 'javax.swing.JPanel'; Clase = 'PanelTarjeta'; Quitar = @('background', 'border'); Titulo = $titulo })
            } else {
                $color = if ((Test-HijoDePestanas $nodo) -or (Test-DentroDeTarjeta $nodo)) { $FONDO_TARJETA } else { $FONDO_PANTALLA }
                Set-Fondo $doc $nodo $color
                [void]$cambios.Add(@{ Nombre = $nombre; Original = $null; Setter = 'setBackground'; Color = $color.java })
            }
            continue
        }

        if ($clase -eq 'javax.swing.JSeparator') {
            Set-ColorPropiedad $doc $nodo 'foreground' $BORDE
            [void]$cambios.Add(@{ Nombre = $nombre; Original = $null; Setter = 'setForeground'; Color = $BORDE.java })
            continue
        }

        if (-not $TIPOS.ContainsKey($clase)) { continue }
        $tipo = $TIPOS[$clase]
        $quitar = @($tipo.Quitar)

        if ($clase -eq 'javax.swing.JButton') {
            $texto = Get-Propiedad $nodo 'text'
            if ($null -ne $texto -and $texto.GetAttribute('value').Trim() -ne '') { $quitar += 'icon' }
        }
        if ($clase -eq 'javax.swing.JLabel') {
            $frente = Get-Propiedad $nodo 'foreground'
            if ($null -ne $frente -and (Test-ColorOscuro $frente)) { $quitar += 'foreground' }
        }

        foreach ($p in $quitar) { [void](Remove-Propiedad $nodo $p) }
        $nodo.SetAttribute('class', "$PAQUETE.$($tipo.Clase)")
        [void]$cambios.Add(@{ Nombre = $nombre; Original = $clase; Clase = $tipo.Clase; Quitar = $quitar })
    }

    $extras = @{}
    foreach ($definicion in $Propiedades) {
        if ($definicion -notmatch '^(?<archivo>[^:]+):(?<comp>\w+)\.(?<prop>\w+)=(?<valor>.+)$') { continue }
        if (-not $rutaForm.EndsWith($Matches.archivo)) { continue }
        $comp = $Matches.comp; $prop = $Matches.prop; $valor = $Matches.valor
        $nodo = $doc.SelectSingleNode("//*[@name='$comp']")
        if ($null -eq $nodo) { continue }
        if ($valor -match '^\d+$') {
            Set-PropiedadSimple $doc $nodo $prop 'int' $valor
            $literal = $valor
        } else {
            Set-PropiedadSimple $doc $nodo $prop 'java.lang.String' $valor
            $literal = '"' + $valor + '"'
        }
        if (-not $extras.ContainsKey($comp)) { $extras[$comp] = New-Object System.Collections.ArrayList }
        [void]$extras[$comp].Add("$comp.$(ConvertTo-NombreSetter $prop)($literal);")
    }

    $todas = $java -split "`r?`n"
    $iniInit = -1; $finInit = -1; $iniVars = -1; $finVars = -1
    for ($i = 0; $i -lt $todas.Count; $i++) {
        if ($iniInit -lt 0 -and $todas[$i] -match 'GEN-BEGIN:initComponents') { $iniInit = $i }
        elseif ($finInit -lt 0 -and $todas[$i] -match 'GEN-END:initComponents') { $finInit = $i }
        elseif ($iniVars -lt 0 -and $todas[$i] -match 'GEN-BEGIN:variables') { $iniVars = $i }
        elseif ($finVars -lt 0 -and $todas[$i] -match 'GEN-END:variables') { $finVars = $i }
    }
    if ($iniInit -lt 0 -or $finInit -lt $iniInit -or $iniVars -lt 0 -or $finVars -lt $iniVars -or $iniVars -lt $finInit) {
        Write-Warning "$rutaJava : no se encontraron las zonas generadas por NetBeans; se omite"
        continue
    }

    $lineas = New-Object System.Collections.ArrayList
    $lineas.AddRange($todas[$iniInit..$finInit])
    $variables = New-Object System.Collections.ArrayList
    $variables.AddRange($todas[$iniVars..$finVars])

    foreach ($c in $cambios) {
        $n = [regex]::Escape($c.Nombre)
        if ($null -ne $c.Original) {
            $original = [regex]::Escape($c.Original)
            $nueva = "$PAQUETE.$($c.Clase)"
            for ($i = 0; $i -lt $lineas.Count; $i++) {
                $l = $lineas[$i]
                if ($l -match "^\s*$n = new $original(<[^>]*>)?\(\);") {
                    $lineas[$i] = [regex]::Replace($l, "new $original(<[^>]*>)?\(\)", "new $nueva()")
                }
            }
            for ($i = 0; $i -lt $variables.Count; $i++) {
                $l = $variables[$i]
                if ($l -match "^\s*private $original(<[^>]*>)? $n;") {
                    $variables[$i] = [regex]::Replace($l, "private $original(<[^>]*>)? ", "private $nueva ")
                }
            }
            $setters = @($c.Quitar | ForEach-Object { ConvertTo-NombreSetter $_ })
            for ($i = $lineas.Count - 1; $i -ge 0; $i--) {
                $l = $lineas[$i]
                foreach ($s in $setters) {
                    if ($l -match "^\s*$n\.$s\(") {
                        if ($c.Clase -eq 'PanelTarjeta' -and $s -eq 'setBorder' -and $c.Titulo) {
                            $indent = ($l -replace '^(\s*).*$', '$1')
                            $tituloJava = $c.Titulo.Replace('\', '\\').Replace('"', '\"')
                            $lineas[$i] = "$indent$($c.Nombre).setTitulo(`"$tituloJava`");"
                        } else {
                            $lineas.RemoveAt($i)
                        }
                        break
                    }
                }
            }
        } else {
            $sentencia = "$($c.Nombre).$($c.Setter)(new java.awt.Color($($c.Color)));"
            $reemplazada = $false
            for ($i = 0; $i -lt $lineas.Count; $i++) {
                if ($lineas[$i] -match "^\s*$n\.$($c.Setter)\(") {
                    $indent = ($lineas[$i] -replace '^(\s*).*$', '$1')
                    $lineas[$i] = "$indent$sentencia"
                    $reemplazada = $true
                    break
                }
            }
            if (-not $reemplazada) {
                for ($i = 0; $i -lt $lineas.Count; $i++) {
                    $esLayout = $lineas[$i] -match "^\s*javax\.swing\.GroupLayout $($n)Layout = new javax\.swing\.GroupLayout\($n\);" -or $lineas[$i] -match "^\s*$n\.setLayout\("
                    $esPropiedad = $lineas[$i] -match "^\s*$n\.set\w+\(" -and $c.Setter -eq 'setForeground'
                    if ($esLayout -or $esPropiedad) {
                        $indent = ($lineas[$i] -replace '^(\s*).*$', '$1')
                        $lineas.Insert($i, "$indent$sentencia")
                        $reemplazada = $true
                        break
                    }
                }
            }
            if (-not $reemplazada) {
                for ($i = 0; $i -lt $lineas.Count; $i++) {
                    if ($lineas[$i] -match "^\s*$n = new ") {
                        $indent = ($lineas[$i] -replace '^(\s*).*$', '$1')
                        $lineas.Insert($i + 1, "$indent$sentencia")
                        break
                    }
                }
            }
        }
    }
    foreach ($comp in $extras.Keys) {
        $n = [regex]::Escape($comp)
        $inicio = -1
        for ($i = 0; $i -lt $lineas.Count; $i++) { if ($lineas[$i] -match 'GEN-BEGIN:initComponents') { $inicio = $i; break } }
        for ($i = $inicio; $i -lt $lineas.Count; $i++) {
            if ($lineas[$i] -match "^\s*$n\.\w+\(" -and $lineas[$i] -notmatch "^\s*$n = ") {
                $indent = ($lineas[$i] -replace '^(\s*).*$', '$1')
                foreach ($sentencia in $extras[$comp]) { $lineas.Insert($i, "$indent$sentencia"); $i++ }
                break
            }
        }
    }

    $ajustes = New-Object System.Xml.XmlWriterSettings
    $ajustes.Encoding = New-Object System.Text.UTF8Encoding($false)
    $escritor = [System.Xml.XmlWriter]::Create($rutaForm, $ajustes)
    $doc.Save($escritor)
    $escritor.Close()

    $resultado = New-Object System.Collections.ArrayList
    if ($iniInit -gt 0) { $resultado.AddRange($todas[0..($iniInit - 1)]) }
    $resultado.AddRange($lineas)
    if ($iniVars -gt $finInit + 1) { $resultado.AddRange($todas[($finInit + 1)..($iniVars - 1)]) }
    $resultado.AddRange($variables)
    if ($finVars -lt $todas.Count - 1) { $resultado.AddRange($todas[($finVars + 1)..($todas.Count - 1)]) }

    $salto = if ($java.Contains("`r`n")) { "`r`n" } else { "`n" }
    [IO.File]::WriteAllText($rutaJava, ($resultado -join $salto), (New-Object System.Text.UTF8Encoding($false)))

    $convertidos = @($cambios | Where-Object { $null -ne $_.Original }).Count
    $paneles = @($cambios | Where-Object { $null -eq $_.Original }).Count
    Write-Output ("{0}: {1} componentes convertidos, {2} paneles con fondo nuevo" -f [IO.Path]::GetFileName($rutaForm), $convertidos, $paneles)
}
